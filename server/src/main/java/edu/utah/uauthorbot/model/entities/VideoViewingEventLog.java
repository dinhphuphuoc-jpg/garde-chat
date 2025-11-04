package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.model.enums.VideoViewingEventType;
import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "video_viewing_event_log")
public class VideoViewingEventLog {
    @Id
    private String id; //UUID that identifies the event log entry

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_session_id",
            foreignKey = @ForeignKey(name = "FK_video_event_chatbot_session", foreignKeyDefinition=""))
    ChatbotSession chatbotSession;

    @Column(name = "event_ts", nullable = false)
    private Date eventTs;

    @Column(name = "video_time_in_seconds_at_event", nullable = false)
    private int videoTimeInSecondsAtEvent;

    @Column(name = "event_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private VideoViewingEventType eventType;

    @Column(name= "video_id")
    private String videoId;

    public VideoViewingEventLog() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ChatbotSession getChatbotSession() {
        return chatbotSession;
    }

    public void setChatbotSession(ChatbotSession chatbotSession) {
        this.chatbotSession = chatbotSession;
    }

    public Date getEventTs() {
        return eventTs;
    }

    public void setEventTs(Date eventTs) {
        this.eventTs = eventTs;
    }

    public int getVideoTimeInSecondsAtEvent() {
        return videoTimeInSecondsAtEvent;
    }

    public void setVideoSecondsAtEvent(int videoTimeStampAtEvent) {
        this.videoTimeInSecondsAtEvent = videoTimeStampAtEvent;
    }

    public VideoViewingEventType getEventType() {
        return eventType;
    }

    public void setEventType(VideoViewingEventType eventType) {
        this.eventType = eventType;
    }

    public String getVideoId() {
        return videoId;
    }

    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }
}
