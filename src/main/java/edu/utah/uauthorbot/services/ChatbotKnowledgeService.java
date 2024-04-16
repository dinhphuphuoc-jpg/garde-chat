package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.ChatbotKnowledgeDescriptor;

import java.util.List;


public interface ChatbotKnowledgeService {
    List<ChatbotKnowledgeDescriptor> getAll(Long chatbotId, boolean includeKnowledgeText) throws ChatbotException;
    ChatbotKnowledgeDescriptor getById(String id, Long chatbotId);
    ChatbotKnowledgeDescriptor getByUrlId(String id, String chatbotUrlId);
    ChatbotKnowledgeDescriptor create(ChatbotKnowledgeDescriptor chatbotKnowledgeDescriptor, Long chatbotId, boolean enforceCustodianshipCheck) throws ChatbotException;
    void update(ChatbotKnowledgeDescriptor chatbotKnowledgeDescriptor, Long chatbotId) throws ChatbotException;
    void delete(String id, Long chatbotId) throws ChatbotException;
}