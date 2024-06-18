package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.entities.SmsSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;

import java.util.List;
import java.util.Map;

public interface ChatbotSessionService {
    void createSession(ChatbotSession chatbotSession) throws ChatbotException;
    void createSession(ChatbotSession chatbotSession, SmsSession smsSession) throws ChatbotException;
    ChatbotSession createAnonymousSession(Long chatbotId, String profile, String initialIntent, boolean sftpPersist, Map<String, String> slotData) throws ChatbotException;
    void deleteSession(String sessionId);
    void startSessionIfNeeded(String sessionId) throws ChatbotException;
    void updateSessionTranscript(String sessionId, Transcript transcript) throws ChatbotException;
    void updateDataSlotsOnly(String sessionId, Map<String, Object> dataSlots) throws ChatbotException;
    void finishSession(String sessionId, ChatbotSessionStatusReason statusReason) throws ChatbotException;
    ChatbotSession getById(String sessionId);
    List<ChatbotSession> getNotFinishedExpiredSessions();
    ChatbotSessionDescriptor buildChatbotSessionDescriptor(ChatbotSession chatbotSession);
}

