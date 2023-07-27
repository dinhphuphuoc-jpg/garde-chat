package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.ChatbotLargeLanguageModelDescriptor;

import java.util.List;


public interface ChatbotLargeLanguageModelService {
    List<ChatbotLargeLanguageModelDescriptor> getAll(Long chatbotId) throws ChatbotException;
    ChatbotLargeLanguageModelDescriptor getById(String id, Long chatbotId);
    ChatbotLargeLanguageModelDescriptor getByUrlId(String id, String chatbotUrlId);
    void create(ChatbotLargeLanguageModelDescriptor chatbotLargeLanguageModelDescriptor, Long chatbotId) throws ChatbotException;
    void update(ChatbotLargeLanguageModelDescriptor chatbotLargeLanguageModelDescriptor, Long chatbotId) throws ChatbotException;
    void delete(String id, Long chatbotId) throws ChatbotException;
}