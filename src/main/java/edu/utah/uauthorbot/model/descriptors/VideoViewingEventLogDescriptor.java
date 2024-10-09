package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.enums.VideoViewingEventType;

public class VideoViewingEventLogDescriptor {
    private String id; //UUID that identifies the media id
    private String chatbotSessionId;
    private String videoId;
    private Integer videoTimeInSecondsAtEvent;
    private VideoViewingEventType eventType;

    public VideoViewingEventLogDescriptor() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getChatbotSessionId() {
        return chatbotSessionId;
    }

    public void setChatbotSessionId(String chatbotSessionId) {
        this.chatbotSessionId = chatbotSessionId;
    }

    public String getVideoId() {
        return videoId;
    }

    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }

    public VideoViewingEventType getEventType() {
        return eventType;
    }

    public Integer getVideoTimeInSecondsAtEvent() {
        return videoTimeInSecondsAtEvent;
    }

    public void setVideoTimeInSecondsAtEvent(Integer videoTimeInSecondsAtEvent) {
        this.videoTimeInSecondsAtEvent = videoTimeInSecondsAtEvent;
    }

    public void setEventType(VideoViewingEventType eventType) {
        this.eventType = eventType;
    }
}

