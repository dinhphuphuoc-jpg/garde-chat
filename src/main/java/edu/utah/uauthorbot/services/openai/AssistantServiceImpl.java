package edu.utah.uauthorbot.services.openai;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssistantServiceImpl implements AssistantService{
    @Override
    public boolean create(OpenAiAssistantDescriptor openAiAssistantDescriptor) throws ChatbotException {
        return false;
    }

    @Override
    public boolean delete(String assistantId, String apiKey) throws ChatbotException {
        return false;
    }

    @Override
    public OpenAiAssistantDescriptor getById(String assistantId, Long chatbotId) throws ChatbotException {
        return null;
    }

    @Override
    public List<OpenAiAssistantDescriptor> getAll(Long chatbotId) throws ChatbotException {
        return null;
    }

    @Override
    public void update(OpenAiAssistantDescriptor openAiAssistantDescriptor) throws ChatbotException {

    }
}
