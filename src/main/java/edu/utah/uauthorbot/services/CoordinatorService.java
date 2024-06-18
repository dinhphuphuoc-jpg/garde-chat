package edu.utah.uauthorbot.services;


import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;

import java.util.List;
import java.util.Map;

public interface CoordinatorService {
    List<Map<String, Object>> getChatbotsList();
    ChatbotSessionDescriptor getChatbotSessionDescriptor(Long chatbotId, String chatbotSessionSecret, String chatbotSessionId) throws ChatbotException;
    void finishChatbotSession(Long chatbotId, String chatbotSessionSecret, String chatbotSessionId) throws ChatbotException;

    Map<String, Object> launchSmsSession(String sessionId) throws ChatbotException;
    Map<String, Object> launchChatbotSession(String chatbotSessionId, String profile, String initialIntent, boolean sftpPersist, Map<String, String> slotData) throws ChatbotException;
    Map<String, Object> registerChatbotSession(RegistrationDescriptor registrationDescriptor) throws ChatbotException;
}