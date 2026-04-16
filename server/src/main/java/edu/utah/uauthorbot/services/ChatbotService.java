package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.ChatbotValidationErrorException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.NodeTransition;
import edu.utah.uauthorbot.model.descriptors.*;
import edu.utah.uauthorbot.model.entities.*;
import edu.utah.uauthorbot.model.enums.Role;
import edu.utah.uauthorbot.repository.*;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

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
    private final BooleanExpressionEvaluatorService booleanExpressionEvaluatorService;
    private final ChatbotEditLockRepository chatbotEditLockRepository;
    private final UserRepository userRepository;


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
            EntityManager entityManager,

            BooleanExpressionEvaluatorService booleanExpressionEvaluatorService, ChatbotEditLockRepository chatbotEditLockRepository, UserRepository userRepository) {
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
        this.booleanExpressionEvaluatorService = booleanExpressionEvaluatorService;
        this.chatbotEditLockRepository = chatbotEditLockRepository;
        this.userRepository = userRepository;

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
            chatbotDescriptor.setChatNodes(null);
            chatbotDescriptor.setNodeTransitions(null);

            decorateDescriptorChatbotLock(chatbotDescriptor);
            chatbotCustodianService.decorateChatbotDescriptorCustodians(chatbotDescriptor);
            chatbotDescriptors.add(chatbotDescriptor);
        } );

        return chatbotDescriptors;
    }

    /**
     * Retrieves the local Large Language Model (LLM) configuration descriptors associated
     * with a specific chatbot, provided the user is a custodian of the chatbot.
     *
     * @param chatbotId The unique identifier of the chatbot for which the local LLM
     *                  configuration descriptors are to be retrieved.
     * @return A list of {@code LLMModelConfigDescriptor} objects representing the local
     *         LLM configurations of the specified chatbot.
     * @throws ChatbotException If the chatbot does not exist or if the user is not a custodian
     *                          of the specified chatbot.
     */
    public List<LLMModelConfigDescriptor> getLocalLLMConfigsPerChatbot(String chatbotId) throws ChatbotException {
        Chatbot chatbot = chatbotRepository.findById(chatbotId).orElse(null);
        if (chatbot == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        }

        User user = userService.getUserFromUsername(userService.getUsernameFromLoggedUser());
        //verify is the user is a custodian of the bot
        if (!chatbotCustodianService.isUserCustodianOfChatbot(user, descriptorService.buildChatbotDescriptor(chatbot))) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN);
        }
        return chatbot.getLocalLlmModelConfig();
    }


    /**
     * Updates the local LLM (Large Language Model) configuration descriptors for a specific chatbot.
     *
     * @param chatbotId The unique identifier of the chatbot whose local LLM model configurations are to be updated.
     * @param descriptorList A list of {@code LLMModelConfigDescriptor} objects representing the new model configuration settings for the chatbot.
     * @throws ChatbotException If the chatbot does not exist or if the user is not authorized as a custodian of the chatbot.
     */
    public void updateLocalLLMConfigsPerChatbot(String chatbotId, List<LLMModelConfigDescriptor> descriptorList) throws ChatbotException {
        Chatbot chatbot = chatbotRepository.findById(chatbotId).orElse(null);
        if (chatbot == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        }

        User user = userService.getUserFromUsername(userService.getUsernameFromLoggedUser());
        //verify is the user is a custodian of the bot
        if (!chatbotCustodianService.isUserCustodianOfChatbot(user, descriptorService.buildChatbotDescriptor(chatbot))) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN);
        }
        chatbot.setLocalLlmModelConfig(descriptorList);
        chatbotRepository.save(chatbot);

    }


    private void decorateDescriptorChatbotLock(ChatbotDescriptor chatbotDescriptor) {
        ChatbotEditLock chatbotEditLock = chatbotEditLockRepository.findAllByChatbotId(chatbotDescriptor.getId()).stream().findAny().orElse(null);
        if (chatbotEditLock != null) {
            chatbotDescriptor.setEditLock( new ChatbotEditLockDescriptor(chatbotEditLock.getId(), chatbotEditLock.getUser().getUserName(), chatbotEditLock.getLockedTs().toEpochMilli()));
            String loggedUsername = userService.getUsernameFromLoggedUser();
            if (loggedUsername != null && loggedUsername.equals(chatbotEditLock.getUser().getUserName())) {
                chatbotDescriptor.setEditable(true);
            } else {
                chatbotDescriptor.setEditable(false);
            }
        }
        else {
            chatbotDescriptor.setEditable(true);
        }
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
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        }

        chatbotCustodianService.verifyChatbotEditable(chatbotDescriptor);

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
            chatbotKnowledgeService.create(knowledgeDescriptor, chatbotId, enforceCustodianshipCheck);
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

        //attempt lock for the user
        chatbotCustodianService.lockChatbotForEditingForLoggedUser(chatbotDescriptor);
        chatbotCustodianService.decorateChatbotDescriptorCustodians(chatbotDescriptor);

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
        bot.setId(newChatbotId);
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
        Map<String, List<String>> validationErrors = validateChatbotDescriptor(descriptorService.buildChatbotDescriptor(bot));
        if (!validationErrors.isEmpty()) {
            throw new ChatbotValidationErrorException(validationErrors);
        }

        Chatbot existingBot = optionalChatbot.get();
        ChatbotDescriptor existingBotDescriptor = descriptorService.buildChatbotDescriptor(existingBot);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot( existingBotDescriptor);
        chatbotCustodianService.verifyChatbotEditable(existingBotDescriptor);

        existingBot.setTitle(bot.getTitle());

        //this prevents erasing the bot content if empty content is passed.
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


        //this prevents erasing the bot content if empty content is passed.
        if (bot.getOpenAiApiKey() == null || bot.getOpenAiApiKey().trim().isEmpty() || bot.getOpenAiApiKey().trim().isBlank()) {
            bot.setOpenAiApiKey(existingBot.getOpenAiApiKey());
        }

        bot.setUpdateTs(Instant.now());
        chatbotRepository.save(bot);
    }


    /**
     * Updates the header information of a chatbot based on the provided descriptor.
     * This method ensures that the chatbot exists, the logged-in user is its custodian,
     * and the chatbot is checked out for editing by the logged-in user before updating
     * the chatbot's title, description, URL ID, API key, and other relevant details.
     *
     * @param chatbotDescriptor The descriptor containing updated information for the chatbot,
     *        including title, description, URL ID, OpenAI API key, Twilio account, and Redcap account.
     * @throws ChatbotException If the chatbot does not exist, or if the logged-in user is not
     *         authorized to update the chatbot, or if the chatbot has not been properly checked out
     *         for editing by the logged-in user.
     */
    public void updateChatbotHeader (ChatbotDescriptor chatbotDescriptor) throws ChatbotException {
        Chatbot bot = this.chatbotRepository.findById(chatbotDescriptor.getId()).orElse(null);
        if (bot == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        }

        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        chatbotCustodianService.verifyChatbotEditable(chatbotDescriptor);

        bot.setTitle(chatbotDescriptor.getTitle());
        bot.setDescription(chatbotDescriptor.getDescription());
        bot.setUrlId(chatbotDescriptor.getUrlId());

        bot.setTwilioAccount(chatbotDescriptor.getTwilioAccount());
        bot.setRedcapAccount(chatbotDescriptor.getRedcapAccount());

        bot.setUpdateTs(Instant.now());

        this.chatbotRepository.save(bot);
    }

    /**
     * This method validades a chatbot descriptor to make sure of the following.
     * 1. there is at least one chatnode marked as initial chatnode and one marked as final chatnode
     * 2. All nodeTransitions contain an origin node and a destination node.
     * 3. if a nodetransion is marked as passthrough or is coleckting a dataslot, makesure it is the only outgoing transition from the origin node.
     * 4. Make sure end nodes have no outgoing transitions.
     * 5. Make sure Intermediate nodes have at least one outgoing transition and one incoming transition.
     *
     * @param chatbotDescriptor
     * @return a list of error messages if the descriptor is not valid. If the descriptor is valid, the list will be empty.
     */
    private Map<String, List<String>> validateChatbotDescriptor(ChatbotDescriptor chatbotDescriptor) {
        Map<String, List<String>> errorMessagesMap = new HashMap<>();
        //1. check for the presence of an initial node and a final node.
        if (chatbotDescriptor.getChatNodes().stream().filter(chatNode -> chatNode.isStartNode()).findAny().orElse(null) == null) {
            addErrorMessage(errorMessagesMap, "chatbot", "Chatbot must have at least one start chat node");
        }
        if (chatbotDescriptor.getChatNodes().stream().filter(chatNode -> chatNode.isFinishNode()).findAny().orElse(null) == null) {
            addErrorMessage(errorMessagesMap, "chatbot", "Chatbot must have at least one finish chat node");
        }

        //2. all transitions have at least an origin and destination
        List<NodeTransition> orphanTransitions = chatbotDescriptor.getNodeTransitions().stream().filter(nodeTransition -> nodeTransition.getSourceId() == null || nodeTransition.getSourceId().isEmpty() || nodeTransition.getTargetId() == null || nodeTransition.getTargetId().isEmpty()).collect(Collectors.toList());
        orphanTransitions.forEach(
                (nodeTransition) -> {
                    addErrorMessage(errorMessagesMap, nodeTransition.getId(), "Node transition "+nodeTransition.getText()+" must have an origin and destination node");
                });

        //3. if a node transition is a passthrough or is setting a slot, it must be the only transition outbound from a chatnode
        chatbotDescriptor.getNodeTransitions().stream().filter(nodeTransition -> nodeTransition.isPassThroughTransition() || dataSlotIsSet(nodeTransition)).forEach(nodeTransition -> {
            ChatNode originNode = chatbotDescriptor.getChatNodes().stream().filter(chatNode -> chatNode.getId().equals(nodeTransition.getSourceId())).findAny().orElse(null);
            if (originNode == null) {
                addErrorMessage(errorMessagesMap, nodeTransition.getId(), "Node transition "+nodeTransition.getText()+" has an origin node that does not exist in the chatbot");
                return;
            }

            if (originNode.isDecisionNode()) return;

            List<NodeTransition> outboundTransitions = findOutboundTransitions(originNode, chatbotDescriptor);
            if (outboundTransitions.size() != 1) {
                String isPassthroughOrDataSlot = nodeTransition.isPassThroughTransition() ? "passthrough" : "data slot";
                String errorMessage = String.format(
                        "Node transition '%s' is a %s and is associated with chatnode '%s' that has more than one outgoing transition. Please remove the extra transitions.",
                        nodeTransition.getText(),
                        isPassthroughOrDataSlot,
                        originNode.getLabel()
                );
                addErrorMessage(errorMessagesMap, nodeTransition.getId(), errorMessage);
            }
        });

        //4. make sure end nodes have no outgoing transitions
        chatbotDescriptor.getChatNodes().stream().filter(chatNode -> chatNode.isFinishNode()).forEach(chatNode -> {
            List<NodeTransition> outboundTransitions = findOutboundTransitions(chatNode, chatbotDescriptor);
            if (!outboundTransitions.isEmpty()) {
                String errorMessage = String.format(
                        "Chatnode '%s' is a finish node and has outgoing transitions. Please remove the extra transitions.",
                        chatNode.getLabel()
                );
                addErrorMessage(errorMessagesMap, chatNode.getId(), errorMessage);
            }

        });


        //5. make sure intermediate nodes have at least one outgoing transition and one incoming transition
        chatbotDescriptor.getChatNodes().stream().filter(chatNode -> !chatNode.isStartNode() && !chatNode.isFinishNode()).forEach(chatNode -> {
            List<NodeTransition> outboundTransitions = findOutboundTransitions(chatNode, chatbotDescriptor);
            List<NodeTransition> inboundTransitions = findInboundTransitions(chatNode, chatbotDescriptor);
            if (outboundTransitions.isEmpty() || inboundTransitions.isEmpty()) {
                String errorMessage = String.format(
                        "Chatnode '%s' is an intermediate node and must have at least one outgoing transition and one incoming transition. Please add an outgoing transition and an incoming transition or remove the chatnode.",
                        chatNode.getLabel()
                );
                addErrorMessage(errorMessagesMap, chatNode.getId(), errorMessage);
            }
        });

        //6. Make sure the decision nodes contain only passthrough outbound transitions.
        chatbotDescriptor.getChatNodes().stream().filter(chatNode -> chatNode.isDecisionNode()).forEach(chatNode -> {
            List<NodeTransition> outboundTransitions = findOutboundTransitions(chatNode, chatbotDescriptor);
            outboundTransitions.forEach(nodeTransition -> {
                if (!nodeTransition.isPassThroughTransition()) {
                    String errorMessage = String.format(
                            "Decision node '%s' contains a transition to chatnode '%s' that is not a passthrough transition. Please remove the extra transition, or change the transition to a passthrough transition.",
                            chatNode.getLabel(),
                            nodeTransition.getTargetId()
                    );
                    addErrorMessage(errorMessagesMap, nodeTransition.getId(), errorMessage);
                }
            });
        });

        //7. Make sure the node transition that contains a valid expression or empty. If the expression is valid, make sure all the variables on the expression are defined data slots or a profile.
        chatbotDescriptor.getNodeTransitions().forEach(nodeTransition -> {
            String error = getErrorIfExpressionIsNotValid(nodeTransition.getConditionExpression());
            if (error != null && !error.isEmpty() && !error.isBlank()) {
                String errorMessage = String.format(
                        "Decision node '%s' contains an invalid expression '%s'. Error: %s; Please remove the expression or change the expression to a valid expression.",
                        nodeTransition.getId(),
                        nodeTransition.getConditionExpression(),
                        error
                );
                addErrorMessage(errorMessagesMap, nodeTransition.getId(), errorMessage);
            } else {
                Set<String> dataSlotsNameSet = chatbotDescriptor.getProperties().getDataSlots().stream().map(dataSlot -> dataSlot.getName().toUpperCase()).collect(Collectors.toSet());
                dataSlotsNameSet.add("PROFILE");
                Set<String> variablesFromExpression = booleanExpressionEvaluatorService.findVariables(nodeTransition.getConditionExpression());
                variablesFromExpression.forEach(variableName -> {
                    if (!dataSlotsNameSet.contains(variableName.toUpperCase())) {
                        String errorMessage = String.format(
                                "Decision node '%s' contains an expression '%s' that references a variable '%s' that does not exist in the chatbot. Please remove the expression or change the expression to a valid expression.",
                                nodeTransition.getId(),
                                nodeTransition.getConditionExpression(),
                                variableName
                        );
                        addErrorMessage(errorMessagesMap, nodeTransition.getId(), errorMessage);
                    }
                });
            }
        });


        return errorMessagesMap;
    }

    private void addErrorMessage(Map<String, List<String>> errorMessageMap, String key, String errorMessage) {
        if (key == null || key.trim().isEmpty() || key.trim().isBlank())
            return;
        if (errorMessageMap.get(key) == null)
            errorMessageMap.put(key, new ArrayList<>());
        errorMessageMap.get(key).add(errorMessage);
    }

    private String getErrorIfExpressionIsNotValid(String expression) {
        if (expression == null || expression.trim().isEmpty() || expression.trim().isBlank())
            return null;
        BooleanExpressionEvaluatorService.ValidationResult validationResult = booleanExpressionEvaluatorService.validateSyntax(expression);

        if (validationResult.isValid())
            return null;
        else
            return validationResult.getErrorMessage();
    }



    private List<NodeTransition> findOutboundTransitions(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor) {
        return chatbotDescriptor.getNodeTransitions()
                .stream()
                .filter( nodeTransition -> nodeTransition.getSourceId().equals(chatNode.getId()) )
                .collect(Collectors.toList());
    }

    private List<NodeTransition> findInboundTransitions(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor) {
        return chatbotDescriptor.getNodeTransitions()
                .stream()
                .filter( nodeTransition -> nodeTransition.getTargetId().equals(chatNode.getId()) )
                .collect(Collectors.toList());
    }



    private boolean dataSlotIsSet(NodeTransition nodeTransition) {
        String valueString = nodeTransition.getDataSlot();
        if (valueString == null)
            return false;
        if (valueString.trim().isEmpty() || valueString.trim().isBlank())
            return false;
        return true;
    }

}
