package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ChatbotSessionServiceImpl implements ChatbotSessionService {
    @Autowired
    ChatbotRepository chatbotRepository;
    @Autowired
    ChatbotSessionRepository chatbotSessionRepository;
    @Autowired
    Serialization serialization;
    @Autowired
    JdbcTemplate jdbcTemplate;
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void createSession(ChatbotSession chatbotSession) throws ChatbotException {
        //prevent to created another chatbot session if id is already existent.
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
        chatbotSession.setDataSlotsJson( this.serialization.serializeDataSlots( chatbotSession.getDataSlots() ) );
        chatbotSession.setTranscriptJson(null);
        chatbotSession.setStatus(ChatbotSessionStatus.CREATED);

        //if no ID is provided, a new one is created
        if (chatbotSession.getId() == null || chatbotSession.getId().isBlank()) {
            chatbotSession.setId(UUID.randomUUID().toString());
        }

        this.chatbotSessionRepository.save(chatbotSession);

        //delete any event (rasa tracker memory) for this session id
        jdbcTemplate.update("delete from events where sender_id = ?", chatbotSession.getId());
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

//        if (chatbotSession.getStatus() != ChatbotSessionStatus.CREATED) {
//            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_ALREADY_STARTED_OR_ALREADY_FINISHED);
//        }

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

        chatbotSession.setTranscript( serialization.deserializeTranscript(chatbotSession.getTranscriptJson()) );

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

}

