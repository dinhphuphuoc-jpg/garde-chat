package edu.utah.uauthorbot.model;

import java.util.LinkedList;
import java.util.List;

public class ChatbotMessage {
    private List<IMessageContent> messageContentList;
    private List<MessageButton> buttons;
    private boolean allowFreeText;

    public ChatbotMessage() {
        this.allowFreeText = false;
    }

    public List<IMessageContent> getMessageContentList() {
        if (messageContentList == null)
            messageContentList = new LinkedList<>();
        return messageContentList;
    }

    public void setMessageContentList(List<IMessageContent> messageContentList) {
        this.messageContentList = messageContentList;
    }

    public List<MessageButton> getButtons() {
        if (buttons == null)
            buttons = new LinkedList<>();
        return buttons;
    }

    public void setButtons(List<MessageButton> buttons) {
        this.buttons = buttons;
    }

    public boolean isAllowFreeText() {
        return allowFreeText;
    }

    public void setAllowFreeText(boolean allowFreeText) {
        this.allowFreeText = allowFreeText;
    }
}
