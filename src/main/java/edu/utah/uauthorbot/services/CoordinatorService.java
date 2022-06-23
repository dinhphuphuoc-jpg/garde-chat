package edu.utah.uauthorbot.services;


import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;

public interface CoordinatorService {
    String launchChatbotSession(String chatbotSessionId) throws ChatbotException;
    String registerChatbotSession(RegistrationDescriptor registrationDescriptor) throws ChatbotException;
}
