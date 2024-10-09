package edu.utah.uauthorbot.model;

public class AlternateLanguageMediaContent {
    private String language;
    private Object content;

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

    public Object getContent() {
        return content;
    }

    public void setContent(Object content) {
        this.content = content;
    }
}
