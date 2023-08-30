package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;

import java.util.List;

public interface ChatbotService {
    List<ChatbotDescriptor> getChatbots();
    ChatbotDescriptor getChatbotById(Long id);
    Long getChatbotIdByUrlId(String urlId);
    Long createChatbot(ChatbotDescriptor chatbot) throws ChatbotException;
    void updateChatbot(ChatbotDescriptor chatbot) throws ChatbotException;
    void trainBot(Long chatbotId, String botRasaModel) throws ChatbotException;
}

