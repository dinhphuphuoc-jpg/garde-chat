package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.User;

import java.util.List;
import java.util.Map;

public interface ChatbotCustodianService {
//    boolean isUserCustodianOfChatbot(String username, Chatbot chatbot);
    boolean isUserCustodianOfChatbot(User user, Chatbot chatbot);
    void verifyLoggedUserIsCustodianOfChatbot(Chatbot chatbot) throws ChatbotException;
}