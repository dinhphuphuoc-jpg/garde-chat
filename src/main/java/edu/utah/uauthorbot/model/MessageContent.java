package edu.utah.uauthorbot.model;

import java.util.LinkedList;
import java.util.List;

public class MessageContent {
    private String recipient_id;
    private String text;
    private String image;
    private String payload;
    private YoutubeVideo youtubeVideo;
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

    public String getRecipient_id() {
        return recipient_id;
    }

    public void setRecipient_id(String recipient_id) {
        this.recipient_id = recipient_id;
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

    public YoutubeVideo getYoutubeVideo() {
        return youtubeVideo;
    }

    public void setYoutubeVideo(YoutubeVideo youtubeVideo) {
        this.youtubeVideo = youtubeVideo;
    }
}
