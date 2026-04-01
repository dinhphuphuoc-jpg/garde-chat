package edu.utah.uauthorbot.exceptions.enums;

import java.util.Locale;
import java.util.ResourceBundle;

public enum ChatbotExceptionErrorMessagesEnum {
    CHATBOT_DOES_NOT_EXIST("Chatbot does not exist or it is not available for the user."),


    CHATBOT_SESSION_ID_ALREADY_EXIST("Chatbot session id already exists."),
    CHATBOT_SECRET_INVALID("Chatbot secret is invalid."),
    CHATBOT_SESSION_DOES_NOT_EXIST("Chatbot session does not exist."),
    CHATBOT_SESSION_HAS_ALREADY_STARTED_OR_ALREADY_FINISHED("Chatbot session has already started or already finished."),
    CHATBOT_SESSION_CLOSED("Chatbot session has already finished."),
    CHATBOT_SESSION_NOT_FOUND("Chatbot session not found."),
    CHATBOT_SESSION_HAS_NOT_STARTED_OR_ALREADY_FINISHED("Chatbot session has not started or already finished."),
    CHATBOT_SESSION_ANONYMOUS_NOT_AVAILABLE("Unable to create anonymous chatbot session."),
    CHATBOT_SESSION_REDCAP_RECORD_ID_NOT_FOUND("Unable to create anonymous chatbot session. Redcap Record ID not found"),
    CHATBOT_REDCAP_ACCOUNT_NOT_CONFIGURED("REDCap account not configured for the chatbot"),
    CHATBOT_SAVE_VALIDATION_ERROR("Chatbot validation error. Please correct the errors before trying to save again."),

    CHATBOT_REGISTRATION_INVALID_START_BY_DATE("Registration start date is invalid. Possibly is in the past."),
    CHATBOT_REGISTRATION_INVALID_FINISH_BY_DATE("Registration finisht date is invalid. Possibly is in the past."),
    CHATBOT_REGISTRATION_INVALID_FINISH_BY_BEFORE_START_BY_DATE("Registration start date is after the finish date."),

    CHATBOT_SECURITY_USER_ALREADY_EXISTS("User already exists."),
    CHATBOT_SECURITY_SIGNUP_UNAVAILABLE("Signup unavailable at this time. Contact a system administrator."),
    CHATBOT_SECURITY_ERROR_CHANGE_PASSWORD("An error occurred when changing password. Try again, if the problem persists, contact a system administrator."),
    CHATBOT_SECURITY_YOU_CANT_CHANGE_OWN_USER("User can't change own user configurations"),
    CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN("User is not a chatbot custodian for this operation."),
    CHATBOT_SECURITY_CHATBOT_LOCKED_FOR_EDITING("The chatbot is being currently locked by another user for editing."),
    CHATBOT_SECURITY_CHATBOT_NOT_CHECKED_OUT_FOR_EDITING("The chatbot is not checked out for editing."),
    CHATBOT_SECURITY_ERROR_USER_NOT_FOUND("User not found for this operation."),
    CHATBOT_SECURITY_USER_NOT_ADMIN_TO_CREATE_CHATBOT("User must be an administrator to create chatbot."),
    CHATBOT_SECURITY_PASSWORD_NOT_STRONG("Password entered is not strong enough. Password must contain at least 8 characters, 1 uppercase letter, 1 lowercase letter, 1 number and 1 special character (e.g. ! @ # $."),
    CHATBOT_SECURITY_ACCESS_TOKEN_EXPIRED("The informed access token has expired."),
    CHATBOT_SECURITY_USER_NOT_ADMIN_TO_MANAGE_LLM_CONFIGS("User must be an administrator manage LLM configs."),


    CHATBOT_TRAINING_LOADING_ERROR("Error during training and loading chatbot. Contact system administrator."),

    CHATBOT_MEDIA_DOES_NOT_EXIST("Chatbot media does not exist."),
    CHATBOT_MEDIA_DUPLICATED_LABEL("Chatbot media label already exist."),

    CHATBOT_LLM_DOES_NOT_EXIST("Chatbot LLM does not exist."),
    CHATBOT_LLM_DUPLICATED_LABEL("Chatbot LLM name already exist."),
    CHATBOT_LLM_OLLAMA_SERVER_ERROR("An error occurred when trying to connect to the Ollama LLM server."),
    CHATBOT_LLM_OLLAMA_SERVER_UNABLE_TO_REMOVE_TEXT_EMBED_MODEL("An attempt to remove Text Embed Model on Ollama LLM server, this is not authorized."),
    CHATBOT_KNOWLEDGE_DOES_NOT_EXIST("Chatbot knowledge does not exist."),
    CHATBOT_KNOWLEDGE_DUPLICATED_LABEL("Chatbot knowledge name already exist."),
    CHATBOT_KNOWLEDGE_CONTENT_TOO_LARGE("Chatbot knowledge text exceeds the maximum allowed size."),
    CHATBOT_DECISION_NODE_DID_NOT_EVALUATE_TRUE_EXPRESSION("Decision node has no applicable transition; all conditions failed."),


    CHATBOT_ASSISTANT_DOES_NOT_EXIST("Chatbot assistant does not exist."),
    CHATBOT_ASSISTANT_EXECUTION_ERROR("Chatbot assistant execution error."),

    CHATBOT_MISSING_OPENAI_API_KEY("Chatbot is missing OpenAi APIKey"),

    INVALID_SMS_PHONE_NUMBER("Invalid phone number. The format should be +15554441122"),
    INVALID_US_MOBILE_PHONE_NUMBER("Invalid mobile phone number. The informed phone is not listed as a US mobile phone number")
    ;


    private final String defaultMessage;

    ChatbotExceptionErrorMessagesEnum(String errorMessage) {
        this.defaultMessage = errorMessage;
    }

    public String getErrorMessage() {
        return defaultMessage;
    }

    // Added method: Retrieve localized error messages.
    public String getLocalizedMessage(Locale locale) {
        try {
            ResourceBundle bundle = ResourceBundle.getBundle("messages", locale);
            return bundle.getString(this.name());
        } catch (Exception e) {
            // Fallback to default message in case of missing translation or other errors
            return defaultMessage;
        }
    }

    // Default to system's locale
    public String getLocalizedMessage() {
        return getLocalizedMessage(Locale.getDefault());
    }
}
