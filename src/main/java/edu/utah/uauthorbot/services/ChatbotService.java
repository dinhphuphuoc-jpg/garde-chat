package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.entities.Chatbot;

public interface ChatbotService {
    Iterable<Chatbot> getChatbots();
    Chatbot getChatbotById(Long id);
    Long getChatbotIdByUrlId(String urlId);
    Long createChatbot(Chatbot chatbot) throws ChatbotException;
    void updateChatbot(Chatbot chatbot) throws ChatbotException;
    void trainBot(Long chatbotId, String botRasaModel) throws ChatbotException;
}

