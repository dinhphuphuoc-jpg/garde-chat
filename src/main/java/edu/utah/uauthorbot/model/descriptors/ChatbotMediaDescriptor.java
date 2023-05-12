package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.model.enums.MediaType;


public class ChatbotMediaDescriptor {
    private String id; //UUID that identifies the media id
    private Long chatbotId;
    private String label;
    private MediaType mediaType;
    private MediaContent mediaContent;

    public ChatbotMediaDescriptor() {
    }

    public ChatbotMediaDescriptor(ChatbotMedia chatbotMedia) {
        this.id = chatbotMedia.getId();
        this.chatbotId = chatbotMedia.getChatbot().getId();
        this.label = chatbotMedia.getLabel();
        this.mediaType = chatbotMedia.getMediaType();
        this.mediaContent = chatbotMedia.getMediaContent();
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getChatbotId() {
        return chatbotId;
    }

    public void setChatbotId(Long chatbotId) {
        this.chatbotId = chatbotId;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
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
