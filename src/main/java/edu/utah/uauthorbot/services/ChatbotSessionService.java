package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Chatbot;
import edu.utah.uauthorbot.model.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;

public interface ChatbotSessionService {
    void createSession(ChatbotSession chatbotSession) throws ChatbotException;
    void deleteSession(String sessionId);
    void startSession(String sessionId) throws ChatbotException;
    void updateSession(String sessionId, String transcriptJson, String dataSlotsJson) throws ChatbotException;
    void finishSession(String sessionId, ChatbotSessionStatusReason statusReason) throws ChatbotException;
    public ChatbotSession getById(String sessionId);
}

