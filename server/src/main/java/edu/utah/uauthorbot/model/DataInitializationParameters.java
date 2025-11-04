package edu.utah.uauthorbot.model;

import edu.utah.uauthorbot.model.descriptors.ChatbotExportImportDescriptor;

public class DataInitializationParameters {
    private String urlId;
    private String title;
    private String username;
    private String password;
    private String openAiApiKey;
    private String twilioPhoneNumber;
    private String twilioSID;
    private String twilioToken;
    private ChatbotExportImportDescriptor importDescriptor;

    public DataInitializationParameters() {
    }

    public String getUrlId() {
        return urlId;
    }

    public void setUrlId(String urlId) {
        this.urlId = urlId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getOpenAiApiKey() {
        return openAiApiKey;
    }

    public void setOpenAiApiKey(String openAiApiKey) {
        this.openAiApiKey = openAiApiKey;
    }

    public String getTwilioPhoneNumber() {
        return twilioPhoneNumber;
    }

    public void setTwilioPhoneNumber(String twilioPhoneNumber) {
        this.twilioPhoneNumber = twilioPhoneNumber;
    }

    public String getTwilioSID() {
        return twilioSID;
    }

    public void setTwilioSID(String twilioSID) {
        this.twilioSID = twilioSID;
    }

    public String getTwilioToken() {
        return twilioToken;
    }

    public void setTwilioToken(String twilioToken) {
        this.twilioToken = twilioToken;
    }

    public ChatbotExportImportDescriptor getImportDescriptor() {
        return importDescriptor;
    }

    public void setImportDescriptor(ChatbotExportImportDescriptor importDescriptor) {
        this.importDescriptor = importDescriptor;
    }
}
