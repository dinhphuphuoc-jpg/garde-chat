package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotEditLockDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotCustodian;
import edu.utah.uauthorbot.model.entities.ChatbotEditLock;
import edu.utah.uauthorbot.model.entities.User;
import edu.utah.uauthorbot.repository.ChatbotCustodianRepository;
import edu.utah.uauthorbot.repository.ChatbotEditLockRepository;
import edu.utah.uauthorbot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ChatbotCustodianService {
    private final UserService userService;
    private final UserRepository userRepository;
    private final ChatbotEditLockRepository chatbotEditLockRepository;
    private final DescriptorService descriptorService;
    private final ChatbotCustodianRepository chatbotCustodianRepository;

    public ChatbotCustodianService(UserService userService, UserRepository userRepository, ChatbotEditLockRepository chatbotEditLockRepository, DescriptorService descriptorService, ChatbotCustodianRepository chatbotCustodianRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.chatbotEditLockRepository = chatbotEditLockRepository;
        this.descriptorService = descriptorService;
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

    /**
     * Locks the provided chatbot for editing by the currently logged-in user.
     * If the chatbot is already locked by another user, no action is taken.
     *
     * @param chatbotDescriptor the descriptor of the chatbot to be locked for editing
     * @throws ChatbotException if an error occurs during the locking process
     */
    public void lockChatbotForEditingForLoggedUser(ChatbotDescriptor chatbotDescriptor) {
        String username = userService.getUsernameFromLoggedUser();
        User user = userRepository.findByUserName(username).orElse(null);
        if (user == null) {return;}

        //if there is a lock already present for the chatbot, return
        ChatbotEditLock editLock = chatbotEditLockRepository.findAllByChatbotId(chatbotDescriptor.getId()).stream().findAny().orElse(null);
        if (editLock != null) {
            chatbotDescriptor.setEditLock( new ChatbotEditLockDescriptor( editLock.getId(), editLock.getUser().getUserName(), editLock.getLockedTs().toEpochMilli()));
            if (editLock.getUser().getId().equals(user.getId()))
                chatbotDescriptor.setEditable(true);
            else
                chatbotDescriptor.setEditable(false);
            return;
        }

        editLock = new ChatbotEditLock();
        editLock.setId(UUID.randomUUID().toString());
        editLock.setUser(user);
        editLock.setChatbot(descriptorService.buildChatbot(chatbotDescriptor));
        editLock.setLockedTs(Instant.now());
        chatbotEditLockRepository.save(editLock);
        ChatbotEditLockDescriptor editLockDescriptor = new ChatbotEditLockDescriptor(editLock.getId(), editLock.getUser().getUserName(), editLock.getLockedTs().toEpochMilli());
        chatbotDescriptor.setEditLock(editLockDescriptor);
        chatbotDescriptor.setEditable(true);
    }

    @Transactional
    public void releaseEditLocksByUser(String username) {
        User user = userRepository.findByUserName(username).orElse(null);
        if (user == null) {return;}
        chatbotEditLockRepository.deleteAllByUserId(user.getId());
    }

    public void verifyChatbotEditable(ChatbotDescriptor chatbotDescriptor) throws ChatbotException {
        lockChatbotForEditingForLoggedUser(chatbotDescriptor);
        if (!chatbotDescriptor.isEditable()) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_CHATBOT_LOCKED_FOR_EDITING);
        }
    }

    /**
     * Updates the provided ChatbotDescriptor instance by populating its custodian set
     * with the usernames of all custodians associated with the specified chatbot.
     *
     * @param chatbotDescriptor the descriptor of the chatbot whose custodians need to be added
     */
    public void decorateChatbotDescriptorCustodians(ChatbotDescriptor chatbotDescriptor) {
        List<ChatbotCustodian> custodianList = chatbotCustodianRepository.findAllByChatbot_UrlId(chatbotDescriptor.getUrlId());

        custodianList.forEach(chatbotCustodian -> {
            chatbotDescriptor.getCustodianSet().add(chatbotCustodian.getUser().getUserName());
        });
    }

}
