package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.OpenAiAssistantRepository;
import edu.utah.uauthorbot.services.llm.LlmConversationService;
import edu.utah.uauthorbot.services.openai.OpenAiService;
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
    private final OpenAiAssistantRepository openAiAssistantRepository;
    private final OpenAiService openAiService;
    private final ChatbotKnowledgeService chatbotKnowledgeService;
    private final LlmConversationService llmConversationService;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public AssistantService(
            ChatbotRepository chatbotRepository,
            ChatbotCustodianService chatbotCustodianService,
            DescriptorService descriptorService,
            OpenAiAssistantRepository openAiAssistantRepository,
            OpenAiService openAiService,
            ChatbotKnowledgeService chatbotKnowledgeService,
            LlmConversationService llmConversationService) {
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianService = chatbotCustodianService;
        this.descriptorService = descriptorService;
        this.openAiAssistantRepository = openAiAssistantRepository;
        this.openAiService = openAiService;
        this.chatbotKnowledgeService = chatbotKnowledgeService;
        this.llmConversationService = llmConversationService;
    }


    
    public boolean create(OpenAiAssistantDescriptor openAiAssistantDescriptor, Long chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        openAiAssistantDescriptor.setOpenaiObject("assistant"); //it is always assistant
        openAiAssistantDescriptor.setChatbotId(chatbotId);
        OpenAiAssistant openAiAssistant = descriptorService.buildOpenAiAssistant(openAiAssistantDescriptor);
        openAiAssistant.setId(UUID.randomUUID().toString());


        try {
            openAiAssistantRepository.save(openAiAssistant);
            this.persistAsOpenaiAssistant(openAiAssistant);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Error creating assistant.", ex.getMessage());
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_KNOWLEDGE_DUPLICATED_LABEL);
        } catch (Exception ex) {
            logger.error("Error creating assistant.", ex.getMessage());
            return false;
        }
        return true;
    }

    
    public boolean delete(String assistantId, Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));

        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        //check if the assistant belongs to the chatbot
        //verify if the assistant we are updating exists and belongs to the chatbot
        Optional<OpenAiAssistant> optionalOpenAiAssistant = openAiAssistantRepository.findById(assistantId);
        if (optionalOpenAiAssistant.isEmpty())
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);
        OpenAiAssistant openAiAssistant = optionalOpenAiAssistant.get();
        if (!openAiAssistant.getChatbot().getId().equals(chatbotDescriptor.getId()))
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);

        //delete assistant from openAi
        try {
            if (openAiService.deleteAssistantWithOpenAi(openAiAssistant))
                openAiAssistantRepository.delete(openAiAssistant);
        } catch (Exception ex) {
            logger.error("Error at deleting assistant with OpenAi", ex);
        }

        return false;
    }

    
    public OpenAiAssistantDescriptor getById(String assistantId, Long chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);


        OpenAiAssistant openAiAssistant = openAiAssistantRepository.findById(assistantId).orElse(null);
        if (openAiAssistant == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);
        return descriptorService.buildOpenAiAssistantDescriptor(openAiAssistant);
    }

    
    public OpenAiAssistantDescriptor getByName(String assistantName, Long chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException {
        Chatbot chatbot = chatbotRepository.findById(chatbotId).orElse(null);
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbot );
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        OpenAiAssistant openAiAssistant = openAiAssistantRepository.findByChatbotAndAndOpenaiName(chatbot, assistantName).orElse(null);
        if (openAiAssistant == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);
        return descriptorService.buildOpenAiAssistantDescriptor(openAiAssistant);
    }

    
    public List<OpenAiAssistantDescriptor> getAll(Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);


        List<OpenAiAssistant> openAiAssistants = openAiAssistantRepository.findAllByChatbot(descriptorService.buildChatbot(chatbotDescriptor));
        List<OpenAiAssistantDescriptor> openAiAssistantDescriptors = new ArrayList<>();
        for (OpenAiAssistant openAiAssistant : openAiAssistants) {
            openAiAssistantDescriptors.add(descriptorService.buildOpenAiAssistantDescriptor(openAiAssistant));
        }
        return openAiAssistantDescriptors;
    }

    
    public void update(OpenAiAssistantDescriptor openAiAssistantDescriptor, Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        openAiAssistantDescriptor.setOpenaiObject("assistant"); //it is always assistant

        //verify if the assistant we are updating exists and belongs to the chatbot
        Optional<OpenAiAssistant> optionalOpenAiAssistant = openAiAssistantRepository.findById(openAiAssistantDescriptor.getId());
        if (optionalOpenAiAssistant.isEmpty())
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);
        OpenAiAssistant openAiAssistant = optionalOpenAiAssistant.get();
        if (openAiAssistant.getChatbot().getId() != openAiAssistantDescriptor.getChatbotId())
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_DOES_NOT_EXIST);


        openAiAssistant.setOpenaiFileIds(openAiAssistantDescriptor.getOpenaiFileIds());
        openAiAssistant.setOpenaiName(openAiAssistantDescriptor.getOpenaiName());
        openAiAssistant.setOpenaiObject(openAiAssistantDescriptor.getOpenaiObject());
        openAiAssistant.setOpenaiInstructions(openAiAssistantDescriptor.getOpenaiInstructions());
        openAiAssistant.setOpenaiModel(openAiAssistantDescriptor.getOpenaiModel());
        openAiAssistant.setOpenaiDescription(openAiAssistantDescriptor.getOpenaiDescription());
        openAiAssistant.setKnowledgeReferenceIds(openAiAssistantDescriptor.getKnowledgeReferenceIds());


        try {
            openAiAssistantRepository.save(openAiAssistant);
            this.persistAsOpenaiAssistant(openAiAssistant);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Error updating assistant.", ex.getMessage());
        } catch (Exception ex) {
            logger.error("Error updating assistant.", ex.getMessage());

        }
    }

    public String testChatbotAssistant(List<String> knowledgeIds, String message, Long chatbotId, String model, String instructions, String chatbotSessionId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        String response = llmConversationService.questionTheContent(knowledgeIds, model, message, instructions, chatbotSessionId, chatbotDescriptor.getOpenAiApiKey());
        return response;

    }


    private void persistAsOpenaiAssistant(OpenAiAssistant openAiAssistant) {
        try {

            boolean createOrUpdateResult = false;
            if (openAiAssistant.getOpenaiId() == null ||openAiAssistant.getOpenaiId().isBlank() || openAiAssistant.getOpenaiId().isEmpty())
                createOrUpdateResult = openAiService.createAssistantWithOpenAi(openAiAssistant);
            else
                createOrUpdateResult = openAiService.updateAssistantWithOpenAi(openAiAssistant);

            if ( createOrUpdateResult ) {
                //now that is persisted with openai, we want to save in persisted in our database too
                openAiAssistantRepository.save(openAiAssistant);
            }
        } catch (Exception e) {
            logger.error("Unable to persist the chatbot assistant with open ai", e);
        }
    }
}
