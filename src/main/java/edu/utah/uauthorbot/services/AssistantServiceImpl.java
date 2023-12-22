package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;
import edu.utah.uauthorbot.repository.OpenAiAssistantRepository;
import edu.utah.uauthorbot.services.openai.OpenAiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class AssistantServiceImpl implements AssistantService {

    @Autowired
    ChatbotService chatbotService;
    @Autowired
    ChatbotCustodianService chatbotCustodianService;
    @Autowired
    DescriptorService descriptorService;
    @Autowired
    OpenAiAssistantRepository openAiAssistantRepository;
    @Autowired
    OpenAiService openAiService;
    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public boolean create(OpenAiAssistantDescriptor openAiAssistantDescriptor, Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(openAiAssistantDescriptor.getChatbotId());
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        openAiAssistantDescriptor.setOpenaiObject("assistant"); //it is always assistant
        openAiAssistantDescriptor.setChatbotId(chatbotId);
        OpenAiAssistant openAiAssistant = descriptorService.buildOpenAiAssistant(openAiAssistantDescriptor);
        openAiAssistant.setId(UUID.randomUUID().toString());


        openAiAssistant.setOpenaiFileIds(Arrays.asList("file1","file22", "file333") );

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

    @Override
    public boolean delete(String assistantId, Long chatbotId) throws ChatbotException {
        return false;
    }

    @Override
    public OpenAiAssistantDescriptor getById(String assistantId, Long chatbotId) throws ChatbotException {
        return null;
    }

    @Override
    public List<OpenAiAssistantDescriptor> getAll(Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId);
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

    @Override
    public void update(OpenAiAssistantDescriptor openAiAssistantDescriptor, Long chatbotId) throws ChatbotException {

    }


    private void persistAsOpenaiAssistant(OpenAiAssistant openAiAssistant) {
        try {
            if ( this.openAiService.createAssistantWithOpenAi(openAiAssistant) ) {
                //now that is persisted with openai, we want to save in persisted in our database too
                openAiAssistantRepository.save(openAiAssistant);
            }
        } catch (Exception e) {
            logger.error("Unable to persist the chatbot assistant with open ai", e);
        }
    }

}
