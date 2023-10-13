package edu.utah.uauthorbot.services;


import edu.utah.uauthorbot.model.MessageContent;
import edu.utah.uauthorbot.model.entities.ChatbotSession;

import java.util.List;

public interface ConversationService {
    List<MessageContent> processConversation(String conversationInput, ChatbotSession chatbotSession);
}