package edu.utah.uauthorbot.model.enums;

public enum ConversationSource {
    CHATBOT("CHATBOT"),
    USER("USER");

    private String source;

    ConversationSource(String source) {
        this.source = source;
    }

    public String getSource() {
        return source;
    }
}


