package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotKnowledgeDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.enums.OpenaiFilePurpose;
import edu.utah.uauthorbot.repository.ChatbotKnowledgeRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.services.openai.OpenAiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of the ChatbotKnowledgeService interface that provides operations for managing chatbot knowledge.
 */
@Service
public class ChatbotKnowledgeServiceImpl implements ChatbotKnowledgeService {

    private final ChatbotRepository chatbotRepository;
    private final ChatbotCustodianService chatbotCustodianService;
    private final ChatbotKnowledgeRepository chatbotKnowledgeRepository;
    private final OpenAiService openAiService;
    private final DescriptorService descriptorService;

    public ChatbotKnowledgeServiceImpl(
            ChatbotRepository chatbotRepository,
            ChatbotCustodianService chatbotCustodianService,
            ChatbotKnowledgeRepository chatbotKnowledgeRepository,
            OpenAiService openAiService,
            DescriptorService descriptorService) {
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianService = chatbotCustodianService;
        this.chatbotKnowledgeRepository = chatbotKnowledgeRepository;
        this.openAiService = openAiService;
        this.descriptorService = descriptorService;
    }


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public List<ChatbotKnowledgeDescriptor> getAll(Long chatbotId, boolean includeKnowledgeText) throws ChatbotException {
        return this.getAllKnowledgeByChatbot(chatbotId, true, includeKnowledgeText);
    }

    private List<ChatbotKnowledgeDescriptor> getAllKnowledgeByChatbot(Long chatbotId, boolean enforceCustodianshipVerification, boolean includeKnowledgeText) throws ChatbotException {
        ChatbotDescriptor chatbot = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbot == null)
            return null;
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbot);

        List<ChatbotKnowledgeDescriptor> chatbotLargeLanguageModelDescriptors = new ArrayList<>();
        chatbotKnowledgeRepository.findAllByChatbot( descriptorService.buildChatbot(chatbot)).stream().forEach(knowledge -> {
            chatbotLargeLanguageModelDescriptors.add(new ChatbotKnowledgeDescriptor(knowledge, includeKnowledgeText));
        } );
        return chatbotLargeLanguageModelDescriptors;
    }

    @Override
    public ChatbotKnowledgeDescriptor getByUrlId(String id, String chatbotUrlId) {
        Long chatbotId = this.chatbotRepository.findChatbotByUrlId(chatbotUrlId).get().getId();
        return this.getById(id, chatbotId);
    }

    @Override
    public ChatbotKnowledgeDescriptor getById(String id, Long chatbotId) {
        ChatbotDescriptor chatbot = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null) );
        if (chatbot == null)
            return null;
        Optional<ChatbotKnowledge> optionalKnowledge = this.chatbotKnowledgeRepository.findById(id);
        if (optionalKnowledge.isEmpty()) {
            return null;
        }
        ChatbotKnowledge chatbotKnowledge = optionalKnowledge.get();
        if (chatbotKnowledge.getChatbot().getId() != chatbotId)
            return null;
        return new ChatbotKnowledgeDescriptor(chatbotKnowledge, true);
    }


    /**
     * Creates a new ChatbotKnowledge object and saves it to the database.
     * Also persists the knowledge as an OpenAI file.
     * Throws ChatbotException if the chatbot with the given ID does not exist,
     * if the logged user is not the custodian of the chatbot, or if there is
     * any error during the creation process.
     *
     * @param chatbotKnowledgeDescriptor The descriptor containing the details of the ChatbotKnowledge
     * @param chatbotId The ID of the chatbot associated with the knowledge
     * @throws ChatbotException If there is an error during the creation process
     * @return The ID of the knowledge just created.
     */
    @Override
    public ChatbotKnowledgeDescriptor create(ChatbotKnowledgeDescriptor chatbotKnowledgeDescriptor, Long chatbotId, boolean enforceCustodianshipCheck) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null) );
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        if (enforceCustodianshipCheck) {
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        }

        ChatbotKnowledge chatbotKnowledge = new ChatbotKnowledge(chatbotKnowledgeDescriptor);
        chatbotKnowledge.setChatbot(descriptorService.buildChatbot(chatbotDescriptor));
        chatbotKnowledge.setId(UUID.randomUUID().toString());
        if (chatbotKnowledgeDescriptor.getReferenceId() == null || chatbotKnowledgeDescriptor.getReferenceId().isEmpty()) {
            chatbotKnowledge.setReferenceId(UUID.randomUUID().toString());
        }

        chatbotKnowledge.setSynchronizedWithOpenai(false);
        try {
            chatbotKnowledgeRepository.save(chatbotKnowledge);
            this.persistAsOpenaiFile(chatbotKnowledge);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Error creating chatbot knowledge.", ex.getMessage());
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_KNOWLEDGE_DUPLICATED_LABEL);
        } catch (Exception ex) {
            logger.error("Error creating chatbot LLM.", ex.getMessage());
        }
        return new ChatbotKnowledgeDescriptor(chatbotKnowledge, false);
    }

    @Override
    public void update(ChatbotKnowledgeDescriptor chatbotKnowledgeDescriptor, Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null) );
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        //need to make sure the media is present on the current chatbot.
        Optional<ChatbotKnowledge> chatbotKnowledgeOptional = chatbotKnowledgeRepository.findById(chatbotKnowledgeDescriptor.getId());
        ChatbotKnowledge knowledgeToUpdate = chatbotKnowledgeOptional.isPresent() ? chatbotKnowledgeOptional.get() : null;
        if (knowledgeToUpdate == null || knowledgeToUpdate.getChatbot().getId() != chatbotId) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_KNOWLEDGE_DOES_NOT_EXIST);
        }

        knowledgeToUpdate.setName( chatbotKnowledgeDescriptor.getName() );
        knowledgeToUpdate.setKnowledgeText( chatbotKnowledgeDescriptor.getKnowledgeText() );
        chatbotKnowledgeRepository.save(knowledgeToUpdate);
        this.persistAsOpenaiFile(knowledgeToUpdate);
    }

    private void persistAsOpenaiFile(ChatbotKnowledge chatbotKnowledge) {
        chatbotKnowledge.setOpenaiPurpose(OpenaiFilePurpose.assistants); //here we hardcode for type assistants, we may want to change this in the future.
        try {
            if ( this.openAiService.createFileWithOpenAi(chatbotKnowledge) ) {
                //now that is persisted with openai, we want to save in persisted in our database too
                chatbotKnowledgeRepository.save(chatbotKnowledge);
            }
        } catch (Exception e) {
            logger.error("Unable to persist the chatbot file with open ai", e);
        }
    }

    @Override
    public void delete(String id, Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null) );

        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        Optional<ChatbotKnowledge> optionalChatbotKnowledge = chatbotKnowledgeRepository.findById(id);
        if (!optionalChatbotKnowledge.isPresent())
            return;
        ChatbotKnowledge chatbotKnowledge = optionalChatbotKnowledge.get();

        chatbotKnowledgeRepository.deleteById(id);
        if (chatbotKnowledge.getOpenaiFileId() != null && !chatbotKnowledge.getOpenaiFileId().isEmpty()) {
            //delete file from openai
            try {
                openAiService.deleteFileWithOpenAi(chatbotKnowledge.getOpenaiFileId(), chatbotKnowledge.getChatbot().getOpenAiApiKey());
            } catch (Exception e) {
                logger.error("Error deleting file  with open ai", e);
            }
        }
    }
}