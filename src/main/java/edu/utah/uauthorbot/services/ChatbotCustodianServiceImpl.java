package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatbotCustodianServiceImpl implements ChatbotCustodianService{
    @Autowired
    UserService userService;


    private Logger logger = LoggerFactory.getLogger(this.getClass());

    public boolean isUserCustodianOfChatbot(String username, Chatbot chatbot) {
        User user = userService.getUserFromUsername(username);
        return isUserCustodianOfChatbot(user, chatbot);
    }


    public boolean isUserCustodianOfChatbot(User user, Chatbot chatbot) {
        return user.getChatbotCustodianSet().stream().filter( chatbotCustodian -> chatbotCustodian.getChatbot().getId() == chatbot.getId()).findAny().isPresent();
    }

}
