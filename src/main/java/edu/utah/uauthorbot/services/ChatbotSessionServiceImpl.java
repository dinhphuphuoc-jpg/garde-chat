package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.DataSlot;
import edu.utah.uauthorbot.model.RedcapAccount;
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
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Service
public class ChatbotSessionServiceImpl implements ChatbotSessionService {
    private final ChatbotService chatbotService;
    private final ChatbotSessionRepository chatbotSessionRepository;
    private final RedcapService redcapService;
    private final DescriptorService descriptorService;
    private final JdbcTemplate jdbcTemplate;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public ChatbotSessionServiceImpl(
            ChatbotService chatbotService,
            ChatbotSessionRepository chatbotSessionRepository,
            RedcapService redcapService,
            DescriptorService descriptorService,
            JdbcTemplate jdbcTemplate) {
        this.chatbotService = chatbotService;
        this.chatbotSessionRepository = chatbotSessionRepository;
        this.descriptorService = descriptorService;
        this.redcapService = redcapService;
        this.jdbcTemplate = jdbcTemplate;
    }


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
        chatbotSession.setDataSlots( chatbotSession.getDataSlots() );

        chatbotSession.setStatus(ChatbotSessionStatus.CREATED);
        chatbotSession.setAnonymous(false);

        //if no ID is provided, a new one is created
        if (chatbotSession.getId() == null || chatbotSession.getId().isBlank()) {
            chatbotSession.setId(UUID.randomUUID().toString());
        }
        this.chatbotSessionRepository.save(chatbotSession);
    }


    @Override
    public ChatbotSession createAnonymousSession(Long chatbotId, String profile, String initialIntent, boolean sftpPersist, Map<String, String> slotData) throws ChatbotException {
        ChatbotDescriptor chatbot = chatbotService.getChatbotById(chatbotId, false);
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
        chatbotSession.setStatus(ChatbotSessionStatus.CREATED);
        chatbotSession.setPersistViaSftpWhenClosed(sftpPersist);

        //set the dataslots from the dataslots defined in the chatbot properties
        Map<String, Object> slotMap = chatbot.getProperties().getDataSlots().stream().collect(Collectors.toMap( DataSlot::getName, DataSlot::getInitialValue));
        chatbotSession.setDataSlots(slotMap);
        //if there's data slots set on the  parameters that they match the dataslots we will use the ones on the parameters
        Map<String, Object> sessionDataSlots = chatbotSession.getDataSlots();
        Iterator<Map.Entry<String, Object>> iterator = sessionDataSlots.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Object> entry = iterator.next();
            if (slotData.containsKey(entry.getKey())) {
                entry.setValue(slotData.get(entry.getKey()));
            }
        }
        chatbotSession.setDataSlots(sessionDataSlots);

        //set the avatars for the new session according to the chatbot properties
        chatbotSession.setUserDisplayName(chatbot.getProperties().getInitialSession().getUserDisplayName());
        chatbotSession.setUserDisplayAvatar(chatbot.getProperties().getInitialSession().getUserDisplayAvatar());
        chatbotSession.setChatbotDisplayName(chatbot.getProperties().getInitialSession().getChatbotDisplayName());
        chatbotSession.setChatbotDisplayAvatar(chatbot.getProperties().getInitialSession().getChatbotDisplayAvatar());
        chatbotSession.setLabel(chatbot.getProperties().getInitialSession().getLabel());

        //set the callback
        chatbotSession.setCallbackUrl(chatbot.getProperties().getInitialSession().getCallbackUrl());

        this.chatbotSessionRepository.save(chatbotSession);

        return chatbotSession;
    }

    @Override
    public void decorateChatbotSessionWithRedcapRecordId(ChatbotSession chatbotSession, String redcapRecordId, Map<String, Object> redcapRecord ) throws ChatbotException {
        if (chatbotSession == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_NOT_FOUND);
        }

        Chatbot chatbot = chatbotSession.getChatbot();
        RedcapAccount redcapAccount = chatbot.getRedcapAccount();
        if (redcapAccount == null || redcapAccount.getServerUrl() == null || redcapAccount.getServerUrl().isEmpty()){
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_REDCAP_ACCOUNT_NOT_CONFIGURED);
        }

        chatbotSession.setRedcapRecordId(redcapRecordId);

        //check if the redcapRecordId parameter is informed. If so, we must retrieve the redcap record, if it does not, throw exception
        if (redcapRecord == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_REDCAP_RECORD_ID_NOT_FOUND);
        }

        //here we attach the redcap record values to the chatbot session
        Map<String, Object> sessionDataSlots = chatbotSession.getDataSlots();
        if (redcapRecordId != null && !redcapRecordId.isEmpty() && redcapRecord != null && !redcapRecord.isEmpty()) {
            redcapRecord.forEach( (key, value) -> {
                sessionDataSlots.put("redcap_"+key, value);
            });
        }
        chatbotSession.setDataSlots(sessionDataSlots);
        chatbotSessionRepository.save(chatbotSession);
    }



    /**
     * This method looks for a session that is assigned to a redcapRecordId. It retrieves the latest session
     * of the chatbot that is in a status CREATED or IN_PROGRESS
     * @param chatbotDescriptor
     * @param redcapRecordId
     * @return
     * @throws ChatbotException
     */
    @Override
    public List<ChatbotSession> findSessionsBasedOnRedcapRecordId(ChatbotDescriptor chatbotDescriptor, String redcapRecordId) throws ChatbotException {
        //find a chatbot session for this chatbot that is open and it contains the redcapRecordId, if one does not exist, a new session is created.

        Chatbot chatbot = descriptorService.buildChatbot(chatbotDescriptor);

        //let's find a session for this redcap record id that is currently created or in_progress.
        List<ChatbotSession> chatbotSessions = chatbotSessionRepository.findAllByChatbotAndRedcapRecordId(chatbot, redcapRecordId);
        return chatbotSessions;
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
    public void startSessionIfNeeded(String sessionId) throws ChatbotException {
        ChatbotSession chatbotSession = this.getById(sessionId);

        if (chatbotSession == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);

        //check if the chatbot session is already closed
        if (chatbotSession.getStatus() == ChatbotSessionStatus.CLOSED)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_ALREADY_FINISHED);

        //start chatbot session if needed
        if (chatbotSession.getStatus() == ChatbotSessionStatus.CREATED) {
            chatbotSession.setStatus(ChatbotSessionStatus.IN_PROGRESS);
            chatbotSession.setStartTs(Utils.now());
            chatbotSessionRepository.save(chatbotSession);
        }
    }

    @Override
    public ChatbotSession getById(String sessionId) {
        ChatbotSession chatbotSession = chatbotSessionRepository.findById(sessionId).orElse(null);
        if (chatbotSession == null) {
            return null;
        }
        return chatbotSession;
    }

    @Override
    public List<ChatbotSession> getNotFinishedExpiredSessions() {
        List<ChatbotSession> chatbotSessions = chatbotSessionRepository.findAllByFinishByBeforeAndStatusNot(Utils.now(), ChatbotSessionStatus.CLOSED);
        return chatbotSessions;
    }

    @Override
    public void updateSessionTranscript(String sessionId, Transcript transcript) throws ChatbotException {
        ChatbotSession chatbotSession = this.getById(sessionId);
        if (chatbotSession == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);

        if (chatbotSession.getStatus() != ChatbotSessionStatus.IN_PROGRESS) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_NOT_STARTED_OR_ALREADY_FINISHED);
        }

        chatbotSession.setLastInteractionTs( Utils.now() );
        chatbotSession.setTranscript(transcript);

        chatbotSessionRepository.save(chatbotSession);
    }


    @Override
    public void updateDataSlotsOnly(String sessionId, Map<String, Object> dataSlots, boolean redcapRecordUpdated) throws ChatbotException {
        ChatbotSession chatbotSession = this.getById(sessionId);
        if (chatbotSession == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);

        if (chatbotSession.getStatus() != ChatbotSessionStatus.IN_PROGRESS) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_NOT_STARTED_OR_ALREADY_FINISHED);
        }
        chatbotSession.setDataSlots(dataSlots);
        chatbotSessionRepository.save(chatbotSession);
        if (redcapRecordUpdated) {
            updateRedcapRecord(chatbotSession);
        }
    }

    private void updateRedcapRecord(ChatbotSession chatbotSession) {
        String redcapRecordId = chatbotSession.getRedcapRecordId();
        RedcapAccount redcapAccount = chatbotSession.getChatbot().getRedcapAccount();
        if (redcapRecordId == null || redcapAccount == null || redcapAccount.getServerUrl() == null || redcapAccount.getServerUrl().isEmpty() ) {
            return;
        }

        Map<String, Object> redcapRecordMap = new HashMap<>();
        chatbotSession.getDataSlots().forEach( (key, value) -> {
            if (key.startsWith("redcap_")) {
                redcapRecordMap.put( key.substring(7), value );
            }
        });
        redcapService.setRedcapRecord(redcapAccount.getServerUrl(), redcapAccount.getApiToken(), redcapRecordId, redcapRecordMap );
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
        chatbotSessionDescriptor.setLabel(chatbotSession.getLabel() );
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
        chatbotSessionDescriptor.setData( chatbotSession.getDataSlots());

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
                case SUPERSEDED:
                    statusReason = "SUPERSEDED";
                    break;
                default:
                    statusReason = "";
                    break;
            }
        }

        chatbotSessionDescriptor.setStatusReason(statusReason);

        chatbotSessionDescriptor.setChatbotDisplayAvatar(chatbotSession.getChatbotDisplayAvatar());
        chatbotSessionDescriptor.setChatbotDisplayName(chatbotSession.getChatbotDisplayName());
        chatbotSessionDescriptor.setUserDisplayAvatar(chatbotSession.getUserDisplayAvatar());
        chatbotSessionDescriptor.setUserDisplayName(chatbotSession.getUserDisplayName());

        return chatbotSessionDescriptor;
    }

}

