package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.AlternateLanguageMediaContent;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotLargeLanguageModelDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.model.entities.LargeLanguageModel;
import edu.utah.uauthorbot.model.enums.LlmType;
import edu.utah.uauthorbot.model.enums.MediaType;

import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatGptCompletionLegacy;
import edu.utah.uauthorbot.repository.ChatbotLargeLanguageModelRepository;
import org.apache.tomcat.util.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ChatbotLargeLanguageModelServiceImpl implements ChatbotLargeLanguageModelService {

    @Autowired
    ChatbotService chatbotService;
    @Autowired
    Serialization serialization;
    @Autowired
    ChatbotCustodianService chatbotCustodianService;
    @Autowired
    ChatbotLargeLanguageModelRepository chatbotLargeLanguageModelRepository;
    @Autowired
    DescriptorService descriptorService;

    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public List<ChatbotLargeLanguageModelDescriptor> getAll(Long chatbotId) throws ChatbotException {
        return this.getAllLargeLanguageModelByChatbot(chatbotId, true);
    }

    /**
     * This is a tes
     * @param chatbotId
     * @param enforceCustodianshipVerification
     * @return
     * @throws ChatbotException
     */
    private List<ChatbotLargeLanguageModelDescriptor> getAllLargeLanguageModelByChatbot(Long chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId);
        if (chatbotDescriptor == null)
            return null;
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        List<ChatbotLargeLanguageModelDescriptor> chatbotLargeLanguageModelDescriptors = new ArrayList<>();
        Chatbot chatbot = descriptorService.buildChatbot(chatbotDescriptor);
        chatbotLargeLanguageModelRepository.findAllByChatbot(chatbot).stream().forEach( model -> {
            if (model.getChatGptCompletionJson() != null && model.getChatGptCompletionJson().trim().length() > 0)
                model.setChatGptCompletion( this.serialization.deserializeFromJson(model.getChatGptCompletionJson(), ChatCompletionRequest.class) );
            if (model.getChatGptCompletionLegacyJson() != null && model.getChatGptCompletionLegacyJson().trim().length() > 0)
                model.setChatGptCompletionLegacy( this.serialization.deserializeFromJson(model.getChatGptCompletionLegacyJson(), ChatGptCompletionLegacy.class) );
            chatbotLargeLanguageModelDescriptors.add(new ChatbotLargeLanguageModelDescriptor(model));
        } );
        return chatbotLargeLanguageModelDescriptors;
    }

    @Override
    public ChatbotLargeLanguageModelDescriptor getByUrlId(String id, String chatbotUrlId) {
        Long chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
        return this.getById(id, chatbotId);
    }

    @Override
    public ChatbotLargeLanguageModelDescriptor getById(String id, Long chatbotId) {
        ChatbotDescriptor chatbot = chatbotService.getChatbotById(chatbotId);
        if (chatbot == null)
            return null;
        Optional<LargeLanguageModel> optionalLlm = this.chatbotLargeLanguageModelRepository.findById(id);
        if (optionalLlm.isEmpty()) {
            return null;
        }
        LargeLanguageModel largeLanguageModel = optionalLlm.get();
        if (largeLanguageModel.getChatbot().getId() != chatbotId)
            return null;

        if (largeLanguageModel.getChatGptCompletionJson() != null && largeLanguageModel.getChatGptCompletionJson().trim().length() > 0)
            largeLanguageModel.setChatGptCompletion( this.serialization.deserializeFromJson(largeLanguageModel.getChatGptCompletionJson(), ChatCompletionRequest.class) );
        if (largeLanguageModel.getChatGptCompletionLegacyJson() != null && largeLanguageModel.getChatGptCompletionLegacyJson().trim().length() > 0)
            largeLanguageModel.setChatGptCompletionLegacy( this.serialization.deserializeFromJson(largeLanguageModel.getChatGptCompletionLegacyJson(), ChatGptCompletionLegacy.class) );


        return new ChatbotLargeLanguageModelDescriptor(largeLanguageModel);
    }

    @Override
    public void create(ChatbotLargeLanguageModelDescriptor chatbotLargeLanguageModelDescriptor, Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId);
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        LargeLanguageModel largeLanguageModel = new LargeLanguageModel(chatbotLargeLanguageModelDescriptor);
        largeLanguageModel.setChatbot(descriptorService.buildChatbot(chatbotDescriptor));
        largeLanguageModel.setId(UUID.randomUUID().toString());
        try {
            largeLanguageModel.setChatGptCompletionJson( this.serialization.serializePojo(largeLanguageModel.getChatGptCompletion()) );
            largeLanguageModel.setChatGptCompletionLegacyJson( this.serialization.serializePojo(largeLanguageModel.getChatGptCompletionLegacy()) );
            chatbotLargeLanguageModelRepository.save(largeLanguageModel);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Error creating chatbot LLM model.", ex.getMessage());
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_DUPLICATED_LABEL);
        } catch (Exception ex) {
            logger.error("Error creating chatbot LLM.", ex.getMessage());
        }


    }

    @Override
    public void update(ChatbotLargeLanguageModelDescriptor chatbotLargeLanguageModelDescriptor, Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId);
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        //need to make sure the media is present on the current chatbot.
        Optional<LargeLanguageModel> chatbotLlmOptional = chatbotLargeLanguageModelRepository.findById(chatbotLargeLanguageModelDescriptor.getId());
        LargeLanguageModel llmToUpdate = chatbotLlmOptional.isPresent() ? chatbotLlmOptional.get() : null;
        if (llmToUpdate == null || llmToUpdate.getChatbot().getId() != chatbotId) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_DOES_NOT_EXIST);
        }

        llmToUpdate.setChatGptCompletion( chatbotLargeLanguageModelDescriptor.getChatGptCompletion() );
        llmToUpdate.setChatGptCompletionLegacy( chatbotLargeLanguageModelDescriptor.getChatGptCompletionLegacy() );
        llmToUpdate.setLlmType( chatbotLargeLanguageModelDescriptor.getLlmType() );
        llmToUpdate.setName( chatbotLargeLanguageModelDescriptor.getName() );

        llmToUpdate.setLocalKnowledgeName(chatbotLargeLanguageModelDescriptor.getLocalKnowledgeName());
        llmToUpdate.setRestrictToLocalKnowledge(chatbotLargeLanguageModelDescriptor.isRestrictToLocalKnowledgeOnly());

        if (llmToUpdate.getChatGptCompletion() != null)
            llmToUpdate.setChatGptCompletionJson(this.serialization.serializePojo(llmToUpdate.getChatGptCompletion()));
        if (llmToUpdate.getChatGptCompletionLegacy() != null)
            llmToUpdate.setChatGptCompletionLegacyJson(this.serialization.serializePojo(llmToUpdate.getChatGptCompletionLegacy()));

        chatbotLargeLanguageModelRepository.save(llmToUpdate);
    }

    @Override
    public void delete(String id, Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId);
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        chatbotLargeLanguageModelRepository.deleteById(id);
    }
}