package edu.utah.uauthorbot.model;

import edu.utah.uauthorbot.model.descriptors.ChatbotExportImportDescriptor;

public class DataInitializationParameters {
    private String urlId;
    private String title;
    private String username;
    private String password;
    private String openAiApiKey;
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

    public ChatbotExportImportDescriptor getImportDescriptor() {
        return importDescriptor;
    }

    public void setImportDescriptor(ChatbotExportImportDescriptor importDescriptor) {
        this.importDescriptor = importDescriptor;
    }
}
