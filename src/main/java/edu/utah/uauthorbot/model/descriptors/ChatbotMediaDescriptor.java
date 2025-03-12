package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.model.enums.MediaType;


public class ChatbotMediaDescriptor {
    private String id; //UUID that identifies the media id
    private String chatbotId;
    private String name;
    private MediaType mediaType;
    private MediaContent mediaContent;

    public ChatbotMediaDescriptor() {
    }

    public ChatbotMediaDescriptor(ChatbotMedia chatbotMedia) {
        this.id = chatbotMedia.getId();
        this.chatbotId = chatbotMedia.getChatbot().getId();
        this.name = chatbotMedia.getName();
        this.mediaType = chatbotMedia.getMediaType();
        this.mediaContent = chatbotMedia.getMediaContent();
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getChatbotId() {
        return chatbotId;
    }

    public void setChatbotId(String chatbotId) {
        this.chatbotId = chatbotId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MediaType getMediaType() {
        return mediaType;
    }

    public void setMediaType(MediaType mediaType) {
        this.mediaType = mediaType;
    }

    public MediaContent getMediaContent() {
        return mediaContent;
    }

    public void setMediaContent(MediaContent mediaContent) {
        this.mediaContent = mediaContent;
    }
}
