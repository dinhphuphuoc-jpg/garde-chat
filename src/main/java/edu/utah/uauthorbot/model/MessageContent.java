package edu.utah.uauthorbot.model;

import java.util.LinkedList;
import java.util.List;

public class MessageContent implements IMessageContent{
    private String text;
    private String image;
    private String payload;
    private YoutubeVideo youtubeVideo;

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
