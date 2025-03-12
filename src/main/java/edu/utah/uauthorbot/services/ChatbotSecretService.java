package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import org.springframework.stereotype.Service;

@Service
public class ChatbotSecretService {
    private final ChatbotService chatbotService;
    private final DescriptorService descriptorService;

    public ChatbotSecretService(ChatbotService chatbotService, DescriptorService descriptorService) {
        this.chatbotService = chatbotService;
        this.descriptorService = descriptorService;
    }

    /**
     * Validates the provided chatbot session secret against the stored secret for the chatbot
     * identified by the given chatbotId. If the validation fails, a delay is introduced before
     * throwing an exception. If the validation succeeds, constructs and returns a {@link Chatbot} object.
     *
     * @param chatbotId the unique identifier of the chatbot to validate
     * @param chatbotSessionSecret the secret associated with the chatbot session to validate
     * @return the validated chatbot as a {@link Chatbot} object
     * @throws ChatbotException if the provided session secret does not match the stored value for the chatbot
     */
    public Chatbot getChatbotValidatingSecret(String chatbotId, String chatbotSessionSecret) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = this.chatbotService.getChatbotById(chatbotId, false);

        if (!chatbotDescriptor.getProperties().getCreateSessionSecret().equals(chatbotSessionSecret)) {
            try {
                Thread.sleep(4000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECRET_INVALID);
        }
        return descriptorService.buildChatbot(chatbotDescriptor);
    }

}
