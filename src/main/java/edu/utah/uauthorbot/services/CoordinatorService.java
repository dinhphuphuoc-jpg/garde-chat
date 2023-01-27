package edu.utah.uauthorbot.services;


import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotTrainedModel;

import java.util.Map;

public interface CoordinatorService {
    Map<String, Object> launchChatbotSession(String chatbotSessionId, String profile, String initialIntent, Map<String, String> slotData) throws ChatbotException;
    Map<String, Object> registerChatbotSession(RegistrationDescriptor registrationDescriptor) throws ChatbotException;

    String getCurrentHashTrainedModel(long chatbotId);
    byte[] getTrainedModel(Long chatbotId, String trainedContentHash);
    void markChatbotTrainedModelAsLoadedByRasa(Long chatbotId, String trainedContentHash);
}