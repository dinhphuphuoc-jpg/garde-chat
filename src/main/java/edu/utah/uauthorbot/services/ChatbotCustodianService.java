package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.User;

import java.util.List;
import java.util.Map;

public interface ChatbotCustodianService {
    boolean isUserCustodianOfChatbot(User user, ChatbotDescriptor chatbotDescriptor);
    void verifyLoggedUserIsCustodianOfChatbot(ChatbotDescriptor chatbotDescriptor) throws ChatbotException;
}