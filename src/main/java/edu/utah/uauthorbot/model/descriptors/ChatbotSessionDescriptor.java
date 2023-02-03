package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.Transcript;

import java.util.Map;

public class ChatbotSessionDescriptor {
    private String sessionId;
    private long createTsMillis;
    private long finishTsMillis;
    private String status;
    private String statusReason;
    private String profile;
    private Map<String, Object> data;
    private Transcript transcript;

    public ChatbotSessionDescriptor() {
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public long getCreateTsMillis() {
        return createTsMillis;
    }

    public void setCreateTsMillis(long createTsMillis) {
        this.createTsMillis = createTsMillis;
    }

    public long getFinishTsMillis() {
        return finishTsMillis;
    }

    public void setFinishTsMillis(long finishTsMillis) {
        this.finishTsMillis = finishTsMillis;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusReason() {
        return statusReason;
    }

    public void setStatusReason(String statusReason) {
        this.statusReason = statusReason;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    public Transcript getConversationTranscript() {
        return transcript;
    }

    public void setTranscript(Transcript transcript) {
        this.transcript = transcript;
    }
}
