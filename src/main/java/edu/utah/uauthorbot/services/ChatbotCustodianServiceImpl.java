package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ChatbotCustodianServiceImpl implements ChatbotCustodianService{
    private final UserService userService;

    public ChatbotCustodianServiceImpl(UserService userService) {
        this.userService = userService;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private boolean isUserCustodianOfChatbot(String username, ChatbotDescriptor chatbotDescriptor) {
        User user = userService.getUserFromUsername(username);
        return isUserCustodianOfChatbot(user, chatbotDescriptor);
    }

    @Override
    public boolean isUserCustodianOfChatbot(User user, ChatbotDescriptor chatbotDescriptor) {
        return user.getChatbotCustodianSet().stream().filter( chatbotCustodian -> chatbotCustodian.getChatbot().getId() == chatbotDescriptor.getId()).findAny().isPresent();
    }

    @Override
    public void verifyLoggedUserIsCustodianOfChatbot(ChatbotDescriptor chatbotDescriptor) throws ChatbotException {
        if (!this.isUserCustodianOfChatbot(userService.getUsernameFromLoggedUser(), chatbotDescriptor)) {
            logger.info("User not a custodian of chatbot id: " + chatbotDescriptor.getId());
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN);
        }
    }
}
