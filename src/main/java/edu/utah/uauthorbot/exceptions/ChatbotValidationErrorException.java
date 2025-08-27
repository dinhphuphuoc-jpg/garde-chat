package edu.utah.uauthorbot.exceptions;

import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;

import java.util.List;
import java.util.Map;

public class ChatbotValidationErrorException extends ChatbotException{
    private Map<String, List<String>> chatbotValidationErrors;

    public ChatbotValidationErrorException(Map<String, List<String>> chatbotValidationErrors) {
        super(ChatbotExceptionErrorMessagesEnum.CHATBOT_SAVE_VALIDATION_ERROR);
        this.chatbotValidationErrors = chatbotValidationErrors;
    }

    public Map<String, List<String>> getChatbotValidationErrors() {
        return chatbotValidationErrors;
    }
}
