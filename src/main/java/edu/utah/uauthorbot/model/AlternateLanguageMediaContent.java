package edu.utah.uauthorbot.model;

import edu.utah.uauthorbot.model.enums.ConversationSource;

public class AlternateLanguageMediaContent {
    private String language;
    private String content;

    public AlternateLanguageMediaContent() {
    }

    public AlternateLanguageMediaContent(String language, String content) {
        this.language = language;
        this.content = content;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
