package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ChatbotSessionServiceImpl implements ChatbotSessionService {
    @Autowired
    ChatbotRepository chatbotRepository;
    @Autowired
    ChatbotSessionRepository chatbotSessionRepository;


    @Override
    public void createSession(ChatbotSession chatbotSession) throws ChatbotException {
        //prevent to created another chatbot session if id is already existent.
        if (chatbotSession.getId() != null
                && !chatbotSession.getId().isBlank()
                && chatbotSessionRepository.existsById(chatbotSession.getId())
        ) {
            throw new ChatbotException("Chatbot session id already exists");
        }

        chatbotSession.setCreateTs( now() );
        chatbotSession.setFinishTs( null );
        chatbotSession.setStartTs(null);
        chatbotSession.setLastInteractionTs( null );
        chatbotSession.setDataSlotsJson(null);
        chatbotSession.setTranscriptJson(null);
        chatbotSession.setStatus(ChatbotSessionStatus.NOT_STARTED);

        //if no ID is provided, a new one is created
        if (chatbotSession.getId() == null || chatbotSession.getId().isBlank()) {
            chatbotSession.setId(UUID.randomUUID().toString());
        }

        this.chatbotSessionRepository.save(chatbotSession);
    }

    @Override
    public void deleteSession(String sessionId) {
        this.chatbotSessionRepository.deleteById(sessionId);
    }


    @Override
    public void startSession(String sessionId) throws ChatbotException {
        ChatbotSession chatbotSession = this.getById(sessionId);
        if (chatbotSession == null)
            throw new ChatbotException("Chatbot session not existent");

        if (chatbotSession.getStatus() != ChatbotSessionStatus.NOT_STARTED) {
            throw new ChatbotException("Unable to start chatbot session. It has already started or it is finished");
        }

        chatbotSession.setStatus(ChatbotSessionStatus.STARTED);
        chatbotSession.setStartTs( now() );
        chatbotSessionRepository.save(chatbotSession);
    }

    @Override
    public ChatbotSession getById(String sessionId) {
        Optional<ChatbotSession> sessionOptional = chatbotSessionRepository.findById(sessionId);
        if (!sessionOptional.isPresent()) {
            return null;
        }
        return sessionOptional.get();
    }

    @Override
    public void updateSession(String sessionId, String transcriptJson, String dataSlotsJson) throws ChatbotException {
        ChatbotSession chatbotSession = this.getById(sessionId);
        if (chatbotSession == null)
            throw new ChatbotException("Chatbot session not existent");

        if (chatbotSession.getStatus() != ChatbotSessionStatus.STARTED) {
            throw new ChatbotException("Unable to update chatbot session. It has already not yet started or already finished");
        }

        chatbotSession.setLastInteractionTs( now() );
        chatbotSession.setTranscriptJson(transcriptJson);
        chatbotSession.setDataSlotsJson(dataSlotsJson);

        chatbotSessionRepository.save(chatbotSession);

    }

    @Override
    public void finishSession(String sessionId) throws ChatbotException {
        ChatbotSession chatbotSession = this.getById(sessionId);
        if (chatbotSession == null)
            throw new ChatbotException("Chatbot session not existent");

        if (chatbotSession.getStatus() != ChatbotSessionStatus.STARTED) {
            throw new ChatbotException("Unable to update chatbot session. It has already not yet started or already finished");
        }

        chatbotSession.setLastInteractionTs( now() );
        chatbotSession.setFinishTs( now() );
        chatbotSession.setStatus(ChatbotSessionStatus.FINISHED);

        chatbotSessionRepository.save(chatbotSession);


    }


    private Date now() {
        return Date.from( Instant.now() );
    }
}

