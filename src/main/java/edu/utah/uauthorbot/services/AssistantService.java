package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;

import java.util.List;

public interface AssistantService {
    boolean create(OpenAiAssistantDescriptor openAiAssistantDescriptor, Long chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException;
    boolean delete(String assistantId, Long chatbotId) throws ChatbotException;
    OpenAiAssistantDescriptor getById(String assistantId, Long chatbotId, boolean enforceCustodianShipVerification) throws ChatbotException;
    OpenAiAssistantDescriptor getByName(String assistantName, Long chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException;
    List<OpenAiAssistantDescriptor> getAll(Long chatbotId) throws ChatbotException;
    void update(OpenAiAssistantDescriptor openAiAssistantDescriptor, Long chatbotId) throws ChatbotException;
}
