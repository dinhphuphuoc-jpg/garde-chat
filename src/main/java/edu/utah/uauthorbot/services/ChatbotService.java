package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.*;
import edu.utah.uauthorbot.model.entities.*;
import edu.utah.uauthorbot.model.enums.Role;
import edu.utah.uauthorbot.repository.ChatbotKnowledgeRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.AiAssistantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import java.time.Instant;
import java.util.*;

@Service
public class ChatbotService {
    private final ChatbotRepository chatbotRepository;
    private final UserService userService;
    private final ChatbotCustodianService chatbotCustodianService;
    private final AiAssistantRepository assistantRepository;
    private final AssistantService assistantService;
    private final ChatbotKnowledgeService chatbotKnowledgeService;
    private final ChatbotKnowledgeRepository chatbotKnowledgeRepository;
    private final ChatbotMediaService chatbotMediaService;
    private final DescriptorService descriptorService;
    private final JdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public ChatbotService(
            ChatbotRepository chatbotRepository,
            UserService userService,
            ChatbotCustodianService chatbotCustodianService,
            AiAssistantRepository assistantRepository,
            AssistantService assistantService,
            ChatbotKnowledgeService chatbotKnowledgeService,
            ChatbotKnowledgeRepository chatbotKnowledgeRepository,
            ChatbotMediaService chatbotMediaService,
            DescriptorService descriptorService,
            JdbcTemplate jdbcTemplate,
            EntityManager entityManager

    ) {
        this.chatbotRepository = chatbotRepository;
        this.userService = userService;
        this.chatbotCustodianService = chatbotCustodianService;
        this.assistantRepository = assistantRepository;
        this.assistantService = assistantService;
        this.chatbotKnowledgeService = chatbotKnowledgeService;
        this.chatbotKnowledgeRepository = chatbotKnowledgeRepository;
        this.chatbotMediaService = chatbotMediaService;
        this.descriptorService = descriptorService;
        this.jdbcTemplate = jdbcTemplate;
        this.entityManager = entityManager;
    }

    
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

            //decorate the descriptor to check if the chatbot is editable.
            chatbotCustodianService.decorateChatbotDescriptorForEditableChatbot(chatbotDescriptor);

            chatbotDescriptors.add(chatbotDescriptor);
        } );


        return chatbotDescriptors;
    }

    
    public ChatbotExportImportDescriptor generateChatbotExport(String chatbotId) throws ChatbotException{
        Chatbot chatbot = chatbotRepository.findById(chatbotId).orElse(null);
        if (chatbot == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        }

        User user = userService.getUserFromUsername(userService.getUsernameFromLoggedUser());
        //verify is the user is a custodian of the bot
        if (!chatbotCustodianService.isUserCustodianOfChatbot(user, descriptorService.buildChatbotDescriptor(chatbot))) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        }

        ChatbotExportImportDescriptor exportDescriptor = new ChatbotExportImportDescriptor();

        exportDescriptor.setChatbot(descriptorService.buildChatbotDescriptor(chatbot));
        List<AiAssistant> assistants = assistantRepository.findAllByChatbot(chatbot);
        for (AiAssistant assistant : assistants) {
            exportDescriptor.getAiAssistantList().add(descriptorService.buildOpenAiAssistantDescriptor(assistant));
        }


        //set knowlege list (just like we just did with assistants
        List<ChatbotKnowledge> chatbotKnowledges = chatbotKnowledgeRepository.findAllByChatbot(chatbot);
        for (ChatbotKnowledge chatbotKnowledge :  chatbotKnowledges) {
            exportDescriptor.getKnowledgeList().add(new ChatbotKnowledgeDescriptor(chatbotKnowledge, true));
        }

        //lastly we set the chatbot media
        List<ChatbotMediaDescriptor> chatbotMedias = chatbotMediaService.getAll(chatbotId);
        exportDescriptor.setMediaList(chatbotMedias);

        //here we remove the openAiApi key from the descriptor before we return it
        exportDescriptor.getChatbot().setOpenAiApiKey(null);

        return exportDescriptor;
    }

    /**
     * The following steps are performed to import the chatbot.
     * 1. Check if the user has custodianship privileges on the target chatbot (chatbotId). Throws ChatbotException if not
     * 2. If the imported chatbot, contains content that must be created in OpenAi, like Assistants, and files, the target chatbot must have an OpenAI API Key. Throws exception if not.
     * 3. Delete the content from the existing bot. This includes Media Library, Assistants and Knowledge Library items
     * 4. Create Media Library items based on the descriptor content
     * 5. Create Knowledge Items and persist them in OpenAI. The new knowledge items will have new IDs, and we need to update the IDs
     * 6. Same as step 5, but for assistants.
     * 7. Copy the chatbot content from the Descriptor, except urlid and openai api key, and title
     * @param chatbotId
     * @param descriptor
     * @throws ChatbotException
     */
    @Transactional
    
    public void importChatbot(String chatbotId, ChatbotExportImportDescriptor descriptor, boolean enforceCustodianshipCheck) throws ChatbotException {
        //step 1.
        Chatbot chatbot = chatbotRepository.findById(chatbotId).orElse(null);
        if (chatbot == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        }

        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbot);
        if (enforceCustodianshipCheck) {
//
//            User user = userService.getUserFromUsername(userService.getUsernameFromLoggedUser());
//            if (!chatbotCustodianService.isUserCustodianOfChatbot(user, descriptorService.buildChatbotDescriptor(chatbot))) {
//                throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
//            }
//
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        }
        chatbotCustodianService.verifyIfChatbotEditingIsCheckedOutByLoggedUser(chatbotDescriptor);


        //Step 2
        if ( (descriptor.getAiAssistantList() != null && !descriptor.getAiAssistantList().isEmpty()) ||
                (descriptor.getKnowledgeList() != null && !descriptor.getKnowledgeList().isEmpty())
        ) {
            if (chatbot.getOpenAiApiKey() == null || chatbot.getOpenAiApiKey().isEmpty()) {
                throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_MISSING_OPENAI_API_KEY);
            }
        }

        //Step 3.a - Delete existing media
        chatbotMediaService.deleteAll(chatbot, enforceCustodianshipCheck);
        //Step 3.b - Delete existing AI Assistants
        assistantRepository.deleteAllByChatbot(chatbot);
        //Step 3.c - Delete all knowledge
        chatbotKnowledgeRepository.deleteAllByChatbot(chatbot);

        //these two lines is to force a transaction to take place.
        this.entityManager.flush();
        this.entityManager.clear();

        //Step 4
        for (ChatbotMediaDescriptor mediaDescriptor : descriptor.getMediaList()) {
            chatbotMediaService.create(mediaDescriptor, chatbotId, enforceCustodianshipCheck);
        }

        //Step 5
        for (ChatbotKnowledgeDescriptor knowledgeDescriptor : descriptor.getKnowledgeList()) {
            ChatbotKnowledgeDescriptor newKnowledgeDescriptor = chatbotKnowledgeService.create(knowledgeDescriptor, chatbotId, enforceCustodianshipCheck);
        }

        //Step 6
        for (AiAssistantDescriptor aiAssistantDescriptor : descriptor.getAiAssistantList()) {
            assistantService.create(aiAssistantDescriptor, chatbotId, false);
        }

        //Step 7
        chatbot.setChatNodes( descriptor.getChatbot().getChatNodes() );
        chatbot.setContent(descriptor.getChatbot().getContent());
        chatbot.setNodeTransitions(descriptor.getChatbot().getNodeTransitions() );
        chatbot.setProperties(descriptor.getChatbot().getProperties());
        chatbotRepository.save(chatbot);

    }

    private boolean isUserAdmin(User user) {
        return user.getUserRoles().stream().filter(userRole -> userRole.getRole() == Role.ROLE_ADMIN).findAny().isPresent();
    }

    
    public ChatbotDescriptor getChatbotById(String id, boolean enforceCustodianshipCheck) throws ChatbotException{
        if (id == null)
            return null;
        Chatbot chatbot = chatbotRepository.findById(id).orElse(null);

        if (chatbot == null) {
            return null;
        }
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbot);
        if (enforceCustodianshipCheck)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        //decorate the descriptor to check if the chatbot is editable.
        chatbotCustodianService.decorateChatbotDescriptorForEditableChatbot(chatbotDescriptor);


        return chatbotDescriptor;
    }

    
    public String getChatbotIdByUrlId(String urlId) {
        try {
            String chatbotId = jdbcTemplate.queryForObject("select id from chatbot where url_id = ? ", String.class, urlId);
            return chatbotId;
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    //a chatbot can only be created if the user is a admin
    
    public String createChatbot(ChatbotDescriptor bot) throws ChatbotException {
        User user = userService.getUserFromUsername(userService.getUsernameFromLoggedUser());
        if (!isUserAdmin(user)) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_CREATE_CHATBOT);
        }

        Chatbot chatbot = descriptorService.buildChatbot(bot);
        String newChatbotId = UUID.randomUUID().toString();
        chatbot.setId(newChatbotId);
        chatbot.setCreateTs(Instant.now());

        Chatbot savedChatbot = chatbotRepository.saveAndFlush(chatbot);

        //now make the user who create the bot with custodian privileges
        Set<String> userSet = new HashSet<>();
        Set<ChatbotCustodian> custodianSet = userService.getUserFromUsername(user.getUserName()).getChatbotCustodianSet();
        custodianSet.forEach( chatbotCustodian -> userSet.add(chatbotCustodian.getChatbot().getId()) );
        userSet.add(savedChatbot.getId());
        userService.updateUserCustodianshipSet(user.getId(), userSet );

        return newChatbotId;
    }

    //a bot can only be updated if the user is listed as the custodian of the bot
    
    public void updateChatbot (ChatbotDescriptor chatbotDescriptor) throws ChatbotException {
        Chatbot bot = descriptorService.buildChatbot(chatbotDescriptor);
        if (bot.getId() == null) {
            return;
        }
        Optional<Chatbot> optionalChatbot = chatbotRepository.findById(bot.getId());
        if (!optionalChatbot.isPresent())
            return;

        Chatbot existingBot = optionalChatbot.get();
        ChatbotDescriptor existingBotDescriptor = descriptorService.buildChatbotDescriptor(existingBot);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot( existingBotDescriptor);
        chatbotCustodianService.verifyIfChatbotEditingIsCheckedOutByLoggedUser( existingBotDescriptor);

        existingBot.setTitle(bot.getTitle());

        //this prevents to erase the bot content if empty content is passed.
        if (bot.getContent() == null || bot.getContent().trim().isEmpty() || bot.getContent().trim().isBlank()) {
            bot.setContent(existingBot.getContent());
        }
        //we do the same as anterior for chatnodes and transitions
        if (bot.getChatNodes() == null || bot.getChatNodes().isEmpty()) {
            bot.setChatNodes(existingBot.getChatNodes());
        }
        if (bot.getNodeTransitions() == null || bot.getNodeTransitions().isEmpty()) {
            bot.setNodeTransitions(existingBot.getNodeTransitions());
        }


        //this prevents to erase the bot content if empty content is passed.
        if (bot.getOpenAiApiKey() == null || bot.getOpenAiApiKey().trim().isEmpty() || bot.getOpenAiApiKey().trim().isBlank()) {
            bot.setOpenAiApiKey(existingBot.getOpenAiApiKey());
        }

        bot.setUpdateTs(Instant.now());
        chatbotRepository.save(bot);
    }
}
