package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.User;

public interface ChatbotCustodianService {
    boolean isUserCustodianOfChatbot(User user, ChatbotDescriptor chatbotDescriptor);
    void verifyLoggedUserIsCustodianOfChatbot(ChatbotDescriptor chatbotDescriptor) throws ChatbotException;
    void decorateChatbotDescriptorForEditableChatbot(ChatbotDescriptor chatbotDescriptor);
    void checkoutChatbotEditing(ChatbotDescriptor chatbotDescriptor) throws ChatbotException;
    void checkinChatbotEditing(ChatbotDescriptor chatbotDescriptor);
    void verifyIfChatbotEditingIsCheckedOutByLoggedUser(ChatbotDescriptor chatbotDescriptor) throws ChatbotException;
}