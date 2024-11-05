package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;

import java.util.List;
import java.util.Map;

public interface ChatbotSessionService {
    void createSession(ChatbotSession chatbotSession) throws ChatbotException;
    ChatbotSession createAnonymousSession(Long chatbotId, String profile, String initialIntent, boolean sftpPersist, Map<String, String> slotData) throws ChatbotException;
    List<ChatbotSession> findSessionsBasedOnRedcapRecordId(ChatbotDescriptor chatbotDescriptor, String redcapRecordId) throws ChatbotException;
    void decorateChatbotSessionWithRedcapRecordId(ChatbotSession chatbotSession, String redcapRecordId, Map<String, Object> redcapRecord ) throws ChatbotException;
    void deleteSession(String sessionId);
    void startSessionIfNeeded(String sessionId) throws ChatbotException;
    void updateSessionTranscript(String sessionId, Transcript transcript) throws ChatbotException;
    void updateDataSlotsOnly(String sessionId, Map<String, Object> dataSlots, boolean redcapRecordUpdated) throws ChatbotException;
    void finishSession(String sessionId, ChatbotSessionStatusReason statusReason) throws ChatbotException;
    ChatbotSession getById(String sessionId);
    List<ChatbotSession> getNotFinishedExpiredSessions();
    ChatbotSessionDescriptor buildChatbotSessionDescriptor(ChatbotSession chatbotSession);
}

