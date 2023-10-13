package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.DataSlot;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import edu.utah.uauthorbot.util.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;


import java.util.*;
import java.util.stream.Collectors;


@Service
public class ChatbotSessionServiceImpl implements ChatbotSessionService {
    @Autowired
    ChatbotService chatbotService;
    @Autowired
    ChatbotSessionRepository chatbotSessionRepository;
    @Autowired
    Serialization serialization;
    @Autowired
    DescriptorService descriptorService;
    @Autowired
    JdbcTemplate jdbcTemplate;
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void createSession(ChatbotSession chatbotSession) throws ChatbotException {
        //prevent to create another chatbot session if id is already existent.
        if (chatbotSession.getId() != null
                && !chatbotSession.getId().isBlank()
                && chatbotSessionRepository.existsById(chatbotSession.getId())
        ) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_ID_ALREADY_EXIST);
        }


        Date nowDate = Utils.now();

        if (chatbotSession.getStartBy() != null && chatbotSession.getStartBy().before(nowDate))
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_REGISTRATION_INVALID_START_BY_DATE);
        if (chatbotSession.getFinishBy() != null && chatbotSession.getFinishBy().before(nowDate))
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_REGISTRATION_INVALID_FINISH_BY_DATE);
        if (chatbotSession.getStartBy() != null && chatbotSession.getFinishBy() != null && chatbotSession.getStartBy().after(chatbotSession.getFinishBy()) )
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_REGISTRATION_INVALID_FINISH_BY_BEFORE_START_BY_DATE);

        chatbotSession.setCreateTs( nowDate );
        chatbotSession.setFinishTs( null );
        chatbotSession.setStartTs(null);
        chatbotSession.setLastInteractionTs( null );
        chatbotSession.setDataSlotsJson( this.serialization.serializePojo( chatbotSession.getDataSlots() ) );
        chatbotSession.setTranscriptJson(null);
        chatbotSession.setStatus(ChatbotSessionStatus.CREATED);
        chatbotSession.setAnonymous(false);

        //if no ID is provided, a new one is created
        if (chatbotSession.getId() == null || chatbotSession.getId().isBlank()) {
            chatbotSession.setId(UUID.randomUUID().toString());
        }

        this.chatbotSessionRepository.save(chatbotSession);

        //delete any event (rasa tracker memory) for this session id
        this.deleteRasaTracerMemory(chatbotSession.getId());
    }


    @Override
    public ChatbotSession createAnonymousSession(Long chatbotId, String profile, String initialIntent, boolean sftpPersist, Map<String, String> slotData) throws ChatbotException {
        ChatbotDescriptor chatbot = chatbotService.getChatbotById(chatbotId);
        if (chatbot == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        }

        //check if the chatbot accepts anonymous sessions
        if (!chatbot.getProperties().isAllowAnonymousSession()) {
            logger.info("Chatbot Id " + chatbotId + " does not allow anonymous sessions");
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_ANONYMOUS_NOT_AVAILABLE);
        }

        //check if the number of open anonymous sessions is greater than the max number of session
        int numberOfOpenSessions = this.jdbcTemplate.queryForObject("select count(*) from chatbot_session where is_anonymous=? and status=? and chatbot_id=?", Integer.class, true, ChatbotSessionStatus.IN_PROGRESS.name(), chatbotId);
        if ( chatbot.getProperties().getMaxOpenAnonymousSessions() < numberOfOpenSessions ) {
            logger.info("Chatbot Id " + chatbotId + " reached the maximum number of anonymous sessions.");
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_ANONYMOUS_NOT_AVAILABLE);
        }

        ChatbotSession chatbotSession = new ChatbotSession();
        chatbotSession.setChatbot( descriptorService.buildChatbot(chatbot));
        chatbotSession.setId(UUID.randomUUID().toString());
        chatbotSession.setProfile(profile);
        chatbotSession.setAnonymous(true);
        Date nowDate = Utils.now();
        chatbotSession.setCreateTs( nowDate );
        chatbotSession.setStartBy( nowDate );

        //set the anonymous session finish by time
        Calendar calendar = Calendar.getInstance();
        calendar.setTime( nowDate );
        calendar.add(Calendar.HOUR, chatbot.getProperties().getMaxHoursDurationAnonymousSession());
        chatbotSession.setFinishBy( calendar.getTime() );

        if (initialIntent != null && !initialIntent.isBlank())
            chatbotSession.setInitialIntent(initialIntent);
        else
            chatbotSession.setInitialIntent(chatbot.getProperties().getInitialSession().getInitialIntent());

        chatbotSession.setFinishTs( null );
        chatbotSession.setStartTs(null);
        chatbotSession.setLastInteractionTs( null );
        chatbotSession.setTranscriptJson(null);
        chatbotSession.setStatus(ChatbotSessionStatus.CREATED);
        chatbotSession.setPersistViaSftpWhenClosed(sftpPersist);

        //set the dataslots from the dataslots defined in the chatbot properties
        Map<String, Object> slotMap = chatbot.getProperties().getDataSlots().stream().collect(Collectors.toMap( DataSlot::getName, DataSlot::getInitialValue));
        chatbotSession.setDataSlots(slotMap);
        //if there's data slots set on the  parameters that they match the dataslots we will use the ones on the parameters
        Iterator<Map.Entry<String, Object>> iterator = chatbotSession.getDataSlots().entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Object> entry = iterator.next();
            if (slotData.containsKey(entry.getKey())) {
                entry.setValue(slotData.get(entry.getKey()));
            }
        }

        chatbotSession.setDataSlotsJson( this.serialization.serializePojo( chatbotSession.getDataSlots() ) );

        //set the avatars for the new session according to the chatbot properties
        chatbotSession.setUserDisplayName(chatbot.getProperties().getInitialSession().getUserDisplayName());
        chatbotSession.setUserDisplayAvatar(chatbot.getProperties().getInitialSession().getUserDisplayAvatar());
        chatbotSession.setChatbotDisplayName(chatbot.getProperties().getInitialSession().getChatbotDisplayName());
        chatbotSession.setChatbotDisplayAvatar(chatbot.getProperties().getInitialSession().getChatbotDisplayAvatar());
        chatbotSession.setLabel(chatbot.getProperties().getInitialSession().getLabel());

        //set the callback
        chatbotSession.setCallbackUrl(chatbot.getProperties().getInitialSession().getCallbackUrl());

        this.chatbotSessionRepository.save(chatbotSession);

        //delete any event (rasa tracker memory) for this session id
        this.deleteRasaTracerMemory(chatbotSession.getId());
        return chatbotSession;
    }

    private void deleteRasaTracerMemory (String chatbotSessionId) {
        jdbcTemplate.update("delete from events where sender_id = ?", chatbotSessionId);
    }

    @Override
    public void deleteSession(String sessionId) {
        try {
            this.chatbotSessionRepository.deleteById(sessionId);
            logger.info("Chatbot session deleted. SessionID " + sessionId +".");
        } catch (EmptyResultDataAccessException ex) {
            logger.info("Unable to delete session. SessionID " + sessionId + " not present.");
        }
    }


    @Override
    public void startSession(String sessionId) throws ChatbotException {
        ChatbotSession chatbotSession = this.getById(sessionId);
        if (chatbotSession == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);

        chatbotSession.setStatus(ChatbotSessionStatus.IN_PROGRESS);
        chatbotSession.setStartTs( Utils.now() );
        chatbotSessionRepository.save(chatbotSession);
    }

    @Override
    public ChatbotSession getById(String sessionId) {
        Optional<ChatbotSession> sessionOptional = chatbotSessionRepository.findById(sessionId);
        if (!sessionOptional.isPresent()) {
            return null;
        }

        ChatbotSession chatbotSession = sessionOptional.get();

        if (chatbotSession.getTranscriptJson() != null && !chatbotSession.getTranscriptJson().isEmpty() && !chatbotSession.getTranscriptJson().isBlank()) {
            chatbotSession.setTranscript(serialization.deserializeFromJson(chatbotSession.getTranscriptJson(), Transcript.class ));
        }
        return chatbotSession;
    }

    @Override
    public List<ChatbotSession> getNotFinishedExpiredSessions() {
        List<ChatbotSession> chatbotSessions = chatbotSessionRepository.findAllByFinishByBeforeAndStatusNot(Utils.now(), ChatbotSessionStatus.CLOSED);
        return chatbotSessions;
    }

    @Override
    public void updateSession(String sessionId, String transcriptJson, String dataSlotsJson) throws ChatbotException {
        ChatbotSession chatbotSession = this.getById(sessionId);
        if (chatbotSession == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);

        if (chatbotSession.getStatus() != ChatbotSessionStatus.IN_PROGRESS) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_NOT_STARTED_OR_ALREADY_FINISHED);
        }

        chatbotSession.setLastInteractionTs( Utils.now() );
        chatbotSession.setTranscriptJson(transcriptJson);
        chatbotSession.setDataSlotsJson(dataSlotsJson);
        chatbotSessionRepository.save(chatbotSession);
    }


    @Override
    public void updateDataSlotsOnly(String sessionId, String dataSlotsJson) throws ChatbotException {
        ChatbotSession chatbotSession = this.getById(sessionId);
        if (chatbotSession == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);

        if (chatbotSession.getStatus() != ChatbotSessionStatus.IN_PROGRESS) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_NOT_STARTED_OR_ALREADY_FINISHED);
        }
        chatbotSession.setDataSlotsJson(dataSlotsJson);
        chatbotSessionRepository.save(chatbotSession);
    }


    @Override
    public void finishSession(String sessionId, ChatbotSessionStatusReason statusReason) throws ChatbotException {
        ChatbotSession chatbotSession = this.getById(sessionId);
        if (chatbotSession == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);

        if (chatbotSession.getStatus() == ChatbotSessionStatus.CLOSED) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_ALREADY_FINISHED);
        }

        chatbotSession.setStatusReason(statusReason);

        chatbotSession.setLastInteractionTs( Utils.now() );
        chatbotSession.setFinishTs( Utils.now() );
        chatbotSession.setStatus(ChatbotSessionStatus.CLOSED);

        chatbotSessionRepository.save(chatbotSession);
    }

    @Override
    public ChatbotSessionDescriptor buildChatbotSessionDescriptor(ChatbotSession chatbotSession) {
        ChatbotSessionDescriptor chatbotSessionDescriptor = new ChatbotSessionDescriptor();
        chatbotSessionDescriptor.setSessionId( chatbotSession.getId() );
        chatbotSessionDescriptor.setTranscript( chatbotSession.getTranscript() );
        chatbotSessionDescriptor.setProfile(chatbotSession.getProfile());
        String status;
        switch (chatbotSession.getStatus()) {
            case IN_PROGRESS:
                status = "IN_PROGRESS";
                break;
            case CLOSED:
                status = "CLOSED";
                break;
            case CREATED:
                status = "CREATED";
                break;
            default:
                status = "";
                break;
        }

        chatbotSessionDescriptor.setStatus( status );
        chatbotSessionDescriptor.setCreateTsMillis( chatbotSession.getCreateTs().toInstant().toEpochMilli() );
        if (chatbotSession.getFinishTs() != null)
            chatbotSessionDescriptor.setFinishTsMillis( chatbotSession.getFinishTs().toInstant().toEpochMilli() );
        chatbotSessionDescriptor.setData( serialization.deserializeFromJson(chatbotSession.getDataSlotsJson(), chatbotSessionDescriptor.getData().getClass() ));

        String statusReason = "";
        if (chatbotSession.getStatusReason() != null) {

            switch (chatbotSession.getStatusReason()) {
                case FINISHED_BY_USER:
                    statusReason = "FINISHED_BY_USER";
                    break;
                case FINISHED_BY_SYSTEM_REQUEST:
                    statusReason = "FINISHED_BY_SYSTEM_REQUEST";
                    break;
                case EXPIRED:
                    statusReason = "EXPIRED";
                    break;
                default:
                    statusReason = "";
                    break;
            }
        }

        chatbotSessionDescriptor.setStatusReason(statusReason);
        return chatbotSessionDescriptor;
    }

}

