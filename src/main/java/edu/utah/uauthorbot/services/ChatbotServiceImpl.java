package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;

import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.User;
import edu.utah.uauthorbot.model.enums.Role;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class ChatbotServiceImpl implements ChatbotService{
    @Autowired
    ChatbotRepository chatbotRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    Serialization serialization;
    @Autowired
    RestTemplate restTemplate;
    @Autowired
    UserService userService;
    @Autowired
    ChatbotCustodianService chatbotCustodianService;
    @Autowired
    DescriptorService descriptorService;
    @Autowired
    JdbcTemplate jdbcTemplate;


    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public List<ChatbotDescriptor> getChatbots() {
        User user = userService.getUserFromUsername(userService.getUsernameFromLoggedUser());
        if (user == null)
            return null;
        Iterable<Chatbot> bots = chatbotRepository.findAll();
        List<ChatbotDescriptor> chatbotDescriptors = new ArrayList<>();

        //if user is not admin, filter out bots where user is not custodian
        if (!isUserAdmin(user)) {
            Iterator<Chatbot> chatbotIterator = bots.iterator();
            while (chatbotIterator.hasNext()) {
                Chatbot cb = chatbotIterator.next();
                if (!chatbotCustodianService.isUserCustodianOfChatbot(user, descriptorService.buildChatbotDescriptor(cb)))
                    chatbotIterator.remove();
            }
        }

        bots.forEach( bot -> {
            ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( bot );

            //when we get the list of bots, we don't send the content, hence setting the following properties to null
            chatbotDescriptor.setContent(null);
            chatbotDescriptor.setOpenAiApiKey(null);
            chatbotDescriptor.setChatNodes(null);
            chatbotDescriptor.setNodeTransitions(null);
            chatbotDescriptors.add(chatbotDescriptor);
        } );


        return chatbotDescriptors;
    }


    private boolean isUserAdmin(User user) {
        return user.getUserRoles().stream().filter(userRole -> userRole.getRole() == Role.ROLE_ADMIN).findAny().isPresent();
    }
    @Override
    public ChatbotDescriptor getChatbotById(Long id) {
        if (id == null)
            return null;
        return this.getChatbotFromOptional( chatbotRepository.findById(id) );
    }

    @Override
    public Long getChatbotIdByUrlId(String urlId) {
        try {
            Long chatbotId = jdbcTemplate.queryForObject("select id from chatbot where url_id = ? ", Long.class, urlId);
            return chatbotId;
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    private ChatbotDescriptor getChatbotFromOptional(Optional<Chatbot> optionalChatbot) {
        if (optionalChatbot.isPresent()) {
            ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(optionalChatbot.get());
            return chatbotDescriptor;
        }
        return null;
    }

    //a chatbot can only be created if the user is a admin
    @Override
    public Long createChatbot(ChatbotDescriptor bot) throws ChatbotException {
        User user = userService.getUserFromUsername(userService.getUsernameFromLoggedUser());
        if (!isUserAdmin(user)) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_CREATE_CHATBOT);
        }

        Chatbot chatbot = descriptorService.buildChatbot(bot);

        chatbotRepository.save(chatbot);
        return chatbot.getId();
    }

    //a bot can only be updated if the user is listed as the custodian of the bot
    @Override
    public void updateChatbot (ChatbotDescriptor chatbotDescriptor) throws ChatbotException {
        Chatbot bot = descriptorService.buildChatbot(chatbotDescriptor);
//        bot.setPropertiesJson(serialization.serializeProperties(c.getProperties()));
        if (bot.getId() == null) {
            return;
        }
        Optional<Chatbot> optionalChatbot = chatbotRepository.findById(bot.getId());
        if (!optionalChatbot.isPresent())
            return;

        Chatbot existingBot = optionalChatbot.get();
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot( descriptorService.buildChatbotDescriptor(existingBot));


        existingBot.setTitle(bot.getTitle());

        //this prevents to erase the bot content if empty content is passed.
        if (bot.getContent() == null || bot.getContent().trim().isEmpty() || bot.getContent().trim().isBlank()) {
            bot.setContent(existingBot.getContent());
        }

        //this prevents to erase the bot content if empty content is passed.
        if (bot.getOpenAiApiKey() == null || bot.getOpenAiApiKey().trim().isEmpty() || bot.getOpenAiApiKey().trim().isBlank()) {
            bot.setOpenAiApiKey(existingBot.getOpenAiApiKey());
        }

        chatbotRepository.save(bot);

    }
}
