package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.AiAssistantParameters;
import edu.utah.uauthorbot.model.LlmResponse;
import edu.utah.uauthorbot.model.descriptors.AiAssistantDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.AiAssistant;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.enums.KnowledgeType;
import edu.utah.uauthorbot.repository.AiAssistantRepository;
import edu.utah.uauthorbot.repository.ChatbotKnowledgeRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.services.llm.LlmConversationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AssistantService {

    private final ChatbotRepository chatbotRepository;
    private final ChatbotCustodianService chatbotCustodianService;
    private final DescriptorService descriptorService;
    private final AiAssistantRepository aiAssistantRepository;
    private final LlmConversationService llmConversationService;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ChatbotKnowledgeRepository chatbotKnowledgeRepository;

    public AssistantService(
            ChatbotRepository chatbotRepository,
            ChatbotCustodianService chatbotCustodianService,
            DescriptorService descriptorService,
            AiAssistantRepository aiAssistantRepository,
            LlmConversationService llmConversationService, ChatbotKnowledgeRepository chatbotKnowledgeRepository) {
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianService = chatbotCustodianService;
        this.descriptorService = descriptorService;
        this.aiAssistantRepository = aiAssistantRepository;
        this.llmConversationService = llmConversationService;
        this.chatbotKnowledgeRepository = chatbotKnowledgeRepository;
    }


    
    public boolean create(AiAssistantDescriptor aiAssistantDescriptor, String chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        aiAssistantDescriptor.setChatbotId(chatbotId);
        AiAssistant aiAssistant = descriptorService.buildOpenAiAssistant(aiAssistantDescriptor);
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
        aiAssistant.setLlmModel(aiAssistantDescriptor.getLlmModel());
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

    public LlmResponse testChatbotAssistant(List<String> knowledgeIds, String message, String chatbotId, String model, String instructions, String chatbotSessionId, Double temperature, Double topP, int historyMaxMessages) throws ChatbotException {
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


        LlmResponse response = llmConversationService.runTheAssistant(null, staticKnowledgeIds, liveKnowledgeIds, model, message, instructions, chatbotSessionId, chatbotDescriptor.getOpenAiApiKey(), temperature, topP, historyMaxMessages);
        return response;
    }
}
