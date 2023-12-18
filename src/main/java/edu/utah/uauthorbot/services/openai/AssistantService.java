package edu.utah.uauthorbot.services.openai;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;

import java.util.List;

public interface AssistantService {
    boolean create(OpenAiAssistantDescriptor openAiAssistantDescriptor) throws ChatbotException;
    boolean delete(String assistantId, String apiKey) throws ChatbotException;
    OpenAiAssistantDescriptor getById(String assistantId, Long chatbotId) throws ChatbotException;
    List<OpenAiAssistantDescriptor> getAll(Long chatbotId) throws ChatbotException;
    void update(OpenAiAssistantDescriptor openAiAssistantDescriptor) throws ChatbotException;
}
