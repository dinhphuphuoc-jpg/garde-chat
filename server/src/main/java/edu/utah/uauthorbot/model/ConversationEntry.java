package edu.utah.uauthorbot.model;

import edu.utah.uauthorbot.model.enums.ConversationSource;

import java.util.LinkedList;
import java.util.List;

public class ConversationEntry {
    private ConversationSource source;
    private String chatNodeId;
    private MessageContent content;
    private long datetimeMillis;
    private List<MessageButton> buttons;

    public ConversationEntry() {
    }

    public ConversationSource getSource() {
        return source;
    }

    public void setSource(ConversationSource source) {
        this.source = source;
    }

    public String getChatNodeId() {
        return chatNodeId;
    }

    public void setChatNodeId(String chatNodeId) {
        this.chatNodeId = chatNodeId;
    }

    public MessageContent getContent() {
        return content;
    }

    public void setContent(MessageContent content) {
        this.content = content;
    }

    public long getDatetimeMillis() {
        return datetimeMillis;
    }

    public void setDatetimeMillis(long datetimeMillis) {
        this.datetimeMillis = datetimeMillis;
    }

    public List<MessageButton> getButtons() {
        if (buttons == null)
            buttons = new LinkedList<>();
        return buttons;
    }

    public void setButtons(List<MessageButton> buttons) {
        this.buttons = buttons;
    }
}
