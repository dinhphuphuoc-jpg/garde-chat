package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotCustodian;
import edu.utah.uauthorbot.model.entities.User;
import edu.utah.uauthorbot.model.enums.Role;
import edu.utah.uauthorbot.repository.ChatbotCustodianRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ChatbotCustodianService {
    private final UserService userService;
    private final ChatbotCustodianRepository chatbotCustodianRepository;

    public ChatbotCustodianService(UserService userService, ChatbotCustodianRepository chatbotCustodianRepository) {
        this.userService = userService;
        this.chatbotCustodianRepository = chatbotCustodianRepository;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private boolean isUserCustodianOfChatbot(String username, ChatbotDescriptor chatbotDescriptor) {
        User user = userService.getUserFromUsername(username);
        return isUserCustodianOfChatbot(user, chatbotDescriptor);
    }


    public boolean isUserCustodianOfChatbot(User user, ChatbotDescriptor chatbotDescriptor) {
        return user.getChatbotCustodianSet().stream().filter( chatbotCustodian -> chatbotCustodian.getChatbot().getId().equals(chatbotDescriptor.getId())).findAny().isPresent();
    }


    public void verifyLoggedUserIsCustodianOfChatbot(ChatbotDescriptor chatbotDescriptor) throws ChatbotException {
        String username = userService.getUsernameFromLoggedUser();
        if (!this.isUserCustodianOfChatbot(username, chatbotDescriptor)) {
            logger.info("User not a custodian of chatbot id: " + chatbotDescriptor.getId());
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN);
        }
    }


    public void decorateChatbotDescriptorForEditableChatbot(ChatbotDescriptor chatbotDescriptor) {
        String loggedUsername = userService.getUsernameFromLoggedUser();
        List<ChatbotCustodian> custodianList = chatbotCustodianRepository.findAllByChatbot_UrlId(chatbotDescriptor.getUrlId());

        chatbotDescriptor.setEditable(false);
        chatbotDescriptor.setEditCheckoutInfo("Editing disabled. Check out to enable it");

        custodianList.forEach(chatbotCustodian -> {
            if (chatbotCustodian.getEditCheckoutTs() != null) {
                if (loggedUsername!= null &&chatbotCustodian.getUser().getUserName().equals(loggedUsername)) {
                    chatbotDescriptor.setEditable(true);
                    chatbotDescriptor.setEditCheckoutInfo("Editing enabled. Checked out by you on - " + chatbotCustodian.getEditCheckoutTs());
                } else {
                    chatbotDescriptor.setEditable(false);
                    chatbotDescriptor.setEditCheckoutInfo("Editing disabled. Chatbot currently checked out by "+ chatbotCustodian.getUser().getUserName() +" on "+ chatbotCustodian.getEditCheckoutTs());
                }
                chatbotDescriptor.setEditCheckoutDate(chatbotCustodian.getEditCheckoutTs());
            }
        });
    }

    /***
     * The logged user must be listed as one of the custodians of the chatbot.
     * Then, check if there is one of the custodians already checked out, if so throw exception. however if the
     * current custodian has the chatbot already checked out, do nothing.
     * if so, add the current date and time on the checkoutEditingTs for the user that is trying to checkout the chatbot
     * @param chatbotDescriptor
     * @throws ChatbotException
     */

    public void checkoutChatbotEditing(ChatbotDescriptor chatbotDescriptor) throws ChatbotException {
        final String loggedUsername = userService.getUsernameFromLoggedUser();
        List<ChatbotCustodian> custodianList = chatbotCustodianRepository.findAllByChatbot_UrlId(chatbotDescriptor.getUrlId());

        //if the bot is checked out by another user
        ChatbotCustodian currentCheckedoutUser = custodianList.stream().filter(chatbotCustodian -> chatbotCustodian.getEditCheckoutTs() != null).findAny().orElse(null);
        if (currentCheckedoutUser != null && !currentCheckedoutUser.getUser().getUserName().equals(loggedUsername)) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_CHATBOT_LOCKED_FOR_EDITING);
        } else if (currentCheckedoutUser!= null && currentCheckedoutUser.getUser().getUserName().equals(loggedUsername) ) {
            return;
        }

        ChatbotCustodian loggedUserCustodian = custodianList.stream().filter(chatbotCustodian -> chatbotCustodian.getUser().getUserName().equals(loggedUsername)).findAny().orElse(null);
        if (loggedUserCustodian == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN, "User is not a custodian of this chatbot.");
        } else {
            loggedUserCustodian.setEditCheckoutTs(new Date());
            chatbotCustodianRepository.save(loggedUserCustodian);
        }
    }


    public void verifyIfChatbotEditingIsCheckedOutByLoggedUser(ChatbotDescriptor chatbotDescriptor) throws ChatbotException {
        final String loggedUsername = userService.getUsernameFromLoggedUser();
        User user = userService.getUserFromUsername(loggedUsername);

        if (!isUserCustodianOfChatbot(user, chatbotDescriptor)) {
            logger.info("User not a custodian of chatbot id: " + chatbotDescriptor.getId());
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN, "User is not a custodian of this chatbot.");
        }

        List<ChatbotCustodian> custodianList = chatbotCustodianRepository.findAllByChatbot_UrlId(chatbotDescriptor.getUrlId());

        ChatbotCustodian currentCheckoutCustodian = custodianList.stream().filter(chatbotCustodian -> chatbotCustodian.getEditCheckoutTs() != null).findAny().orElse(null);
        if (currentCheckoutCustodian == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_CHATBOT_NOT_CHECKED_OUT_FOR_EDITING, "The chatbot is not checked out for editing.");
        } else {
            if (currentCheckoutCustodian.getUser().getUserName().equals(loggedUsername)) {
                return;
            } else {
               throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_CHATBOT_LOCKED_FOR_EDITING, "The chatbot is already checked out by another user.");
            }
        }
    }




    public void checkinChatbotEditing(ChatbotDescriptor chatbotDescriptor) {
        final String loggedUsername = userService.getUsernameFromLoggedUser();
        List<ChatbotCustodian> custodianList = chatbotCustodianRepository.findAllByChatbot_UrlId(chatbotDescriptor.getUrlId());

        //check if logged user is, in fact the locked user
        ChatbotCustodian checkedOutCustodian = custodianList.stream().filter(chatbotCustodian -> chatbotCustodian.getUser().getUserName().equals(loggedUsername)).findAny().orElse(null);
        if (checkedOutCustodian == null)
            return;

        //clean the checkout for all users, some OCD here to keep the database with no checkouts hanging.
        for (ChatbotCustodian custodian : custodianList) {
            custodian.setEditCheckoutTs(null);
            chatbotCustodianRepository.save(custodian);
        }
    }

    /**
     * Verifies if the logged user is an admin
     * @throws ChatbotException if the user is not an admin
     */
    public void verifyLoggedUserIsAdmin() throws ChatbotException {
        String username = userService.getUsernameFromLoggedUser();
        User user = userService.getUserFromUsername(username);
        if (user == null || !isUserAdmin(user)) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN);
        }
    }

    /**
     * Checks if a user has the admin role
     * @param user the user to check
     * @return true if the user has the admin role, false otherwise
     */
    private boolean isUserAdmin(User user) {
        return user.getUserRoles().stream()
                .anyMatch(userRole -> userRole.getRole() == Role.ROLE_ADMIN);
    }

    /**
     * Gets the username of the currently logged-in user
     * @return the username of the logged-in user
     */
    public String getLoggedUsername() {
        return userService.getUsernameFromLoggedUser();
    }

    /**
     * Gets all chatbot IDs that the specified user is a custodian of
     * @param username the username to check
     * @return a list of chatbot IDs
     */
    public List<String> getChatbotIdsCustodiedByUser(String username) {
        User user = userService.getUserFromUsername(username);
        if (user == null) {
            return new ArrayList<>();
        }

        return user.getChatbotCustodianSet().stream()
                .map(custodian -> custodian.getChatbot().getId())
                .collect(java.util.stream.Collectors.toList());
    }
}
