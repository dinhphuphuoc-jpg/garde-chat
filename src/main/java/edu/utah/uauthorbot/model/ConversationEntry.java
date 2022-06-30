package edu.utah.uauthorbot.model;

import edu.utah.uauthorbot.model.enums.ConversationSource;

public class ConversationEntry {
    private ConversationSource source;
    private String content;
    private long datetimeMillis;

    public ConversationEntry() {
    }

    public ConversationSource getSource() {
        return source;
    }

    public void setSource(ConversationSource source) {
        this.source = source;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getDatetimeMillis() {
        return datetimeMillis;
    }

    public void setDatetimeMillis(long datetimeMillis) {
        this.datetimeMillis = datetimeMillis;
    }
}
