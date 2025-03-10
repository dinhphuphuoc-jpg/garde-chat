package edu.utah.uauthorbot.model;

import java.util.LinkedList;
import java.util.List;

public class ChatbotMessage {
    private List<IMessageContent> messageContentList;
    private List<MessageButton> buttons;

    public ChatbotMessage() {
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
}
