package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.Transcript;

import java.util.Map;

public class ChatbotSessionDescriptor {
    private String sessionId;
    private long createTsMillis;
    private long finishTsMillis;
    private String status;
    private String statusReason;

    // The mapped transition input means that buttons, if offered,
    // will be offered in a sequence and the chatbot will accept values, 1 for the first button, 2 for the second and so on.
    private Boolean allowMappedTransitionInput;

    // If this flag is set, the chatbot will place an extra utterance, on the selected language, to inform the users about the options.
    private Boolean offerMappedTransitionsInputUtterance;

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

    public Boolean getAllowMappedTransitionInput() {
        return allowMappedTransitionInput;
    }

    public void setAllowMappedTransitionInput(Boolean allowMappedTransitionInput) {
        this.allowMappedTransitionInput = allowMappedTransitionInput;
    }

    public Boolean getOfferMappedTransitionsInputUtterance() {
        return offerMappedTransitionsInputUtterance;
    }

    public void setOfferMappedTransitionsInputUtterance(Boolean offerMappedTransitionsInputUtterance) {
        this.offerMappedTransitionsInputUtterance = offerMappedTransitionsInputUtterance;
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

    public Transcript getTranscript() {
        return transcript;
    }

    public void setTranscript(Transcript transcript) {
        this.transcript = transcript;
    }
}
