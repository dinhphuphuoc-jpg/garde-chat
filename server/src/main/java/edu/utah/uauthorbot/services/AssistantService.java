package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.AiAssistantParameters;
import edu.utah.uauthorbot.model.LlmResponse;
import edu.utah.uauthorbot.model.descriptors.AiAssistantChatHxDescriptor;
import edu.utah.uauthorbot.model.descriptors.AiAssistantDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.LLMModelConfigDescriptor;
import edu.utah.uauthorbot.model.entities.AiAssistant;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.enums.KnowledgeType;
import edu.utah.uauthorbot.repository.AiAssistantRepository;
import edu.utah.uauthorbot.repository.ChatbotKnowledgeRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import edu.utah.uauthorbot.services.llm.LlmConversationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AssistantService {

    private final ChatbotRepository chatbotRepository;
    private final ChatbotCustodianService chatbotCustodianService;
    private final DescriptorService descriptorService;
    private final AiAssistantRepository aiAssistantRepository;
    private final LlmConversationService llmConversationService;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ChatbotKnowledgeRepository chatbotKnowledgeRepository;
    private final ChatbotSessionRepository chatbotSessionRepository;
    private final JdbcTemplate jdbcTemplate;
    private final LLMModelConfigMergeService lLMModelConfigMergeService;

    public AssistantService(
            ChatbotRepository chatbotRepository,
            ChatbotCustodianService chatbotCustodianService,
            DescriptorService descriptorService,
            AiAssistantRepository aiAssistantRepository,
            LlmConversationService llmConversationService, ChatbotKnowledgeRepository chatbotKnowledgeRepository, ChatbotSessionRepository chatbotSessionRepository, JdbcTemplate jdbcTemplate, LLMModelConfigMergeService lLMModelConfigMergeService) {
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianService = chatbotCustodianService;
        this.descriptorService = descriptorService;
        this.aiAssistantRepository = aiAssistantRepository;
        this.llmConversationService = llmConversationService;
        this.chatbotKnowledgeRepository = chatbotKnowledgeRepository;
        this.chatbotSessionRepository = chatbotSessionRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.lLMModelConfigMergeService = lLMModelConfigMergeService;
    }


    
    public boolean create(AiAssistantDescriptor aiAssistantDescriptor, String chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        aiAssistantDescriptor.setChatbotId(chatbotId);

        AiAssistant aiAssistant = descriptorService.buildAiAssistant(aiAssistantDescriptor);
        aiAssistant.setId(UUID.randomUUID().toString());


        try {
            aiAssistantRepository.save(aiAssistant);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Error creating assistant.", ex.getMessage());
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_KNOWLEDGE_DUPLICATED_LABEL);
        } catch (Exception ex) {
            logger.error("Error creating assistant.", ex.getMessage());
            return false;
        }
        return true;
    }

    
    public boolean delete(String assistantId, String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));

        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        //check if the assistant belongs to the chatbot
        //verify if the assistant we are updating exists and belongs to the chatbot
        Optional<AiAssistant> optionalOpenAiAssistant = aiAssistantRepository.findById(assistantId);
        if (optionalOpenAiAssistant.isEmpty())
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);
        AiAssistant aiAssistant = optionalOpenAiAssistant.get();
        if (!aiAssistant.getChatbot().getId().equals(chatbotDescriptor.getId()))
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);

        aiAssistantRepository.delete(aiAssistant);
        return false;
    }

    /**
     * Retrieves an AI assistant descriptor by its identifier, associated with a specific chatbot.
     * This method allows optional verification of the custodianship for the chatbot to ensure
     * the logged-in user is a valid custodian.
     *
     * @param assistantId The unique identifier of the AI assistant to be retrieved.
     * @param chatbotId The unique identifier of the chatbot associated with the AI assistant.
     * @param enforceCustodianshipVerification A boolean flag indicating whether custodianship
     *        verification for the chatbot should be enforced.
     * @return An {@code AiAssistantDescriptor} object containing details of the requested AI assistant.
     * @throws ChatbotException If the chatbot does not exist, the AI assistant does not exist,
     *         or if custodianship verification fails.
     */
    public AiAssistantDescriptor getById(String assistantId, String chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);


        AiAssistant aiAssistant = aiAssistantRepository.findById(assistantId).orElse(null);
        if (aiAssistant == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);

        AiAssistantDescriptor aiAssistantDescriptor = descriptorService.buildOpenAiAssistantDescriptor(aiAssistant);

        if (aiAssistantDescriptor.getParameters() == null) {
            aiAssistantDescriptor.setParameters(new AiAssistantParameters());
            aiAssistantDescriptor.getParameters().setTemperature(0.7);
            aiAssistantDescriptor.getParameters().setTopP(1.0);
            aiAssistantDescriptor.getParameters().setMaxMessagesHx(10);
        }

        return aiAssistantDescriptor;
    }

    
    public AiAssistantDescriptor getByName(String assistantName, String chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException {
        Chatbot chatbot = chatbotRepository.findById(chatbotId).orElse(null);
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbot );
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        AiAssistant aiAssistant = aiAssistantRepository.findByChatbotAndName(chatbot, assistantName).orElse(null);
        if (aiAssistant == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);
        return descriptorService.buildOpenAiAssistantDescriptor(aiAssistant);
    }

    
    public List<AiAssistantDescriptor> getAll(String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);


        List<AiAssistant> aiAssistants = aiAssistantRepository.findAllByChatbot(descriptorService.buildChatbot(chatbotDescriptor));
        List<AiAssistantDescriptor> aiAssistantDescriptors = new ArrayList<>();
        for (AiAssistant aiAssistant : aiAssistants) {
            aiAssistantDescriptors.add(descriptorService.buildOpenAiAssistantDescriptor(aiAssistant));
        }
        return aiAssistantDescriptors;
    }

    
    public void update(AiAssistantDescriptor aiAssistantDescriptor, String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);


        //verify if the assistant we are updating exists and belongs to the chatbot
        AiAssistant aiAssistant = aiAssistantRepository.findById(aiAssistantDescriptor.getId()).orElse(null);
        if (aiAssistant == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);

        if (!aiAssistant.getChatbot().getId().equals(aiAssistantDescriptor.getChatbotId()))
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);


        aiAssistant.setName(aiAssistantDescriptor.getName());
        aiAssistant.setInstructions(aiAssistantDescriptor.getInstructions());
        aiAssistant.setLlmModelConfigName(aiAssistantDescriptor.getLlmModelConfigName());
        aiAssistant.setDescription(aiAssistantDescriptor.getDescription());
        aiAssistant.setKnowledgeReferenceIds(aiAssistantDescriptor.getKnowledgeReferenceIds());
        aiAssistant.setParameters(aiAssistantDescriptor.getParameters());
        aiAssistant.setEnabled(aiAssistantDescriptor.isEnabled());


        try {
            aiAssistantRepository.save(aiAssistant);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Error updating assistant.", ex.getMessage());
        } catch (Exception ex) {
            logger.error("Error updating assistant.", ex.getMessage());
        }
    }

    /**
     * Retrieves the session history of a specified AI assistant associated with a given chatbot.
     * The method validates that the assistant and chatbot exist, and ensures the current user
     * has custody rights over the chatbot.
     *
     * @param chatbotId The unique identifier of the chatbot associated with the AI assistant.
     * @param assistantId The unique identifier of the AI assistant whose session history is being retrieved.
     * @return An AiAssistantChatHxDescriptor object containing information about the AI assistant
     *         and its associated chatbot sessions.
     * @throws ChatbotException If the chatbot does not exist or the current user does not have
     *         custody rights over the chatbot.
     */
    public AiAssistantChatHxDescriptor fetchChatbotSessionsWithAssistant(String chatbotId, String assistantId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        AiAssistantDescriptor aiAssistantDescriptor = this.getById(assistantId, chatbotId, true);

        AiAssistantChatHxDescriptor aiAssistantChatHxDescriptor = new AiAssistantChatHxDescriptor();
        aiAssistantChatHxDescriptor.setAiAssistant(aiAssistantDescriptor);
        List<String> chatbotSessionIds = findChatbotSessionIdsThatUseAssistant(chatbotId, assistantId);
        chatbotSessionIds.forEach(chatbotSessionId -> {
           chatbotSessionRepository.findById(chatbotSessionId).ifPresent(chatbotSession -> {
               aiAssistantChatHxDescriptor.getChatbotSessions().add(descriptorService.buildChatbotSessionDescriptor(chatbotSession));
           });
        });
        return aiAssistantChatHxDescriptor;
    }


    /**
     * Retrieves a list of chatbot session IDs that use a specific assistant
     * by querying the database for sessions matching the given chatbot ID
     * and assistant ID.
     *
     * @param chatbotId the ID of the chatbot to filter sessions.
     * @param assistantId the ID of the assistant to match within the chatbot sessions.
     * @return a list of session IDs that correspond to the given chatbot ID
     *         and have interactions linked to the specified assistant ID.
     */
    private List<String> findChatbotSessionIdsThatUseAssistant(String chatbotId, String assistantId) {
        String sql = "SELECT id from chatbot_session where chatbot_id = ? and \n" +
                "    EXISTS (\n" +
                "        SELECT 1\n" +
                "        FROM jsonb_array_elements(transcript_json :: jsonb ->'entries') AS entry\n" +
                "        WHERE (entry->'content'->'llmMetadata'->>'assistantId') = ?" +
                "    );\n";
        return jdbcTemplate.queryForList(sql, new Object[]{chatbotId, assistantId}, String.class);
    }


    public LlmResponse testChatbotAssistant(List<String> knowledgeIds, String message, String chatbotId, String llmConfigName, String instructions, String chatbotSessionId, Double temperature, Double topP, int historyMaxMessages) throws ChatbotException {
        Chatbot chatbot = chatbotRepository.findById(chatbotId).orElse(null);
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbot);
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        List<String> staticKnowledgeIds = new ArrayList<>();
        List<String> liveKnowledgeIds = new ArrayList<>();
        if (knowledgeIds != null && !knowledgeIds.isEmpty()) {
            knowledgeIds.forEach(knowledgeId -> {
                        chatbotKnowledgeRepository.findByReferenceIdAndChatbot(knowledgeId, chatbot).ifPresent(chatbotKnowledge -> {
                            if (chatbotKnowledge.getKnowledgeType() == KnowledgeType.LIVEDATA) {
                                liveKnowledgeIds.add(chatbotKnowledge.getId());
                            } else {
                                staticKnowledgeIds.add(chatbotKnowledge.getId());
                            }
                        });
                    }
            );
        }


        Map<String, LLMModelConfigDescriptor> llmModelConfigDescriptorMap = lLMModelConfigMergeService.getMergedLLMModelConfigs(chatbotId, true);
        LLMModelConfigDescriptor llmModelConfigDescriptor = llmModelConfigDescriptorMap.get(llmConfigName);

        LlmResponse response = llmConversationService.runTheAssistant(null, staticKnowledgeIds, liveKnowledgeIds, llmModelConfigDescriptor, message, instructions, chatbotSessionId, temperature, topP, historyMaxMessages, null);
        return response;
    }
}
