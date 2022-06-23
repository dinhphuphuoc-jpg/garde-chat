package edu.utah.uauthorbot.exceptions;

import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;

public class ChatbotException extends Exception {

    private ChatbotExceptionErrorMessagesEnum chatbotError;

    public ChatbotException(ChatbotExceptionErrorMessagesEnum chatbotError) {
        super();
        this.chatbotError = chatbotError;
    }

    public ChatbotException(ChatbotExceptionErrorMessagesEnum chatbotError, String message) {
        super(message);
        this.chatbotError = chatbotError;
    }

    public ChatbotExceptionErrorMessagesEnum getChatbotError() {
        return chatbotError;
    }

    public void setChatbotError(ChatbotExceptionErrorMessagesEnum chatbotError) {
        this.chatbotError = chatbotError;
    }
}
