package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;

public interface DescriptorService {
    ChatbotDescriptor buildChatbotDescriptor(Chatbot chatbot);
    Chatbot buildChatbot(ChatbotDescriptor chatbotDescriptor);
}
