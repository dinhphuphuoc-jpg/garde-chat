package edu.utah.uauthorbot.model;

import edu.utah.uauthorbot.model.enums.ConversationSource;

import java.util.LinkedList;
import java.util.List;

public class MessageContent {
    private String text;
    private String image;
    private String payload;
    private List<MessageButton> buttons;

    public MessageContent() {
    }

    public MessageContent(String text) {
        this.text = text;
    }

    public MessageContent(String text, String payload) {
        this.text = text;
        this.payload = payload;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<MessageButton> getButtons() {
        if (this.buttons == null)
            this.buttons = new LinkedList<>();
        return buttons;
    }

    public void setButtons(List<MessageButton> buttons) {
        this.buttons = buttons;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}
