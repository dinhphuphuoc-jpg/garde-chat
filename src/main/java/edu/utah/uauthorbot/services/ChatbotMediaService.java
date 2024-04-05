package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.ChatbotMediaDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;

import java.util.List;


public interface ChatbotMediaService {
    List<ChatbotMediaDescriptor> getAll(Long chatbotId) throws ChatbotException;
    ChatbotMediaDescriptor getById(String id, Long chatbotId);
    ChatbotMediaDescriptor getByUrlId(String id, String chatbotUrlId);
    Object getMediaContentByName(String id, Long chatbotId, String language);
    void create(ChatbotMediaDescriptor chatbotMedia, Long chatbotId, boolean enforceCustodianshipCheck) throws ChatbotException;
    void update(ChatbotMediaDescriptor chatbotMedia, Long chatbotId) throws ChatbotException;
    void delete(String id, Long chatbotId) throws ChatbotException;
    void deleteAll(Chatbot chatbot, boolean enforceCustodianshipCheck) throws ChatbotException;
}