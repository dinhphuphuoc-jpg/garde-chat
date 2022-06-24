package edu.utah.uauthorbot.services;


import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;

import java.util.Map;

public interface CoordinatorService {
    Map<String, Object> launchChatbotSession(String chatbotSessionId) throws ChatbotException;
    Map<String, Object> registerChatbotSession(RegistrationDescriptor registrationDescriptor) throws ChatbotException;
}
