package edu.utah.uauthorbot.services;


import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.MessageContent;
import edu.utah.uauthorbot.model.entities.ChatbotSession;

import java.util.List;

public interface ConversationService {
    List<MessageContent> processConversation(String conversationInput, String messageLabel, ChatbotSession chatbotSession) throws ChatbotException;
}