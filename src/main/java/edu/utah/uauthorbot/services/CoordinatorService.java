package edu.utah.uauthorbot.services;


import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotTrainedModel;

import java.util.List;
import java.util.Map;

public interface CoordinatorService {
    List<Map<String, Object>> getChatbotsList();
    Map<String, Object> getRasaServerStatus(Long chatbotId, String chatbotSessionSecret) throws ChatbotException;
    ChatbotSessionDescriptor getChatbotSessionDescriptor(Long chatbotId, String chatbotSessionSecret, String chatbotSessionId) throws ChatbotException;
    void finishChatbotSession(Long chatbotId, String chatbotSessionSecret, String chatbotSessionId) throws ChatbotException;

    Map<String, Object> launchChatbotSession(String chatbotSessionId, String profile, String initialIntent, boolean sftpPersist, Map<String, String> slotData) throws ChatbotException;
    Map<String, Object> registerChatbotSession(RegistrationDescriptor registrationDescriptor) throws ChatbotException;

    String getCurrentHashTrainedModel(long chatbotId);
    byte[] getTrainedModel(Long chatbotId, String trainedContentHash);
    void markChatbotTrainedModelAsLoadedByRasa(Long chatbotId, String trainedContentHash);
}