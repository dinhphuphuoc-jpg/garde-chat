package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.entities.Chatbot;

public interface ChatbotService {
    Iterable<Chatbot> getChatbots();
    Chatbot getChatbotById(Long id);
    Long createChatbot(Chatbot chatbot);
    void updateChatbot(Chatbot chatbot);
}

