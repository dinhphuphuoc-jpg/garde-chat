package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.Transcript;

import java.util.List;
import java.util.Map;

public class ChatbotSessionDescriptor {
    private String sessionId;
    private String label;
    private long createTsMillis;
    private long finishTsMillis;
    private String status;
    private String statusReason;

    private String userDisplayName;
    private String chatbotDisplayName;
    private String userDisplayAvatar;
    private String chatbotDisplayAvatar;
    private String launchIpAddress;
    private List<String> previousSessionIds;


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

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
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

    public String getUserDisplayName() {
        return userDisplayName;
    }

    public void setUserDisplayName(String userDisplayName) {
        this.userDisplayName = userDisplayName;
    }

    public String getChatbotDisplayName() {
        return chatbotDisplayName;
    }

    public void setChatbotDisplayName(String chatbotDisplayName) {
        this.chatbotDisplayName = chatbotDisplayName;
    }

    public String getUserDisplayAvatar() {
        return userDisplayAvatar;
    }

    public void setUserDisplayAvatar(String userDisplayAvatar) {
        this.userDisplayAvatar = userDisplayAvatar;
    }

    public String getChatbotDisplayAvatar() {
        return chatbotDisplayAvatar;
    }

    public String getLaunchIpAddress() {
        return launchIpAddress;
    }
    public void setLaunchIpAddress(String launchIpAddress) {
        this.launchIpAddress = launchIpAddress;
    }

    public void setChatbotDisplayAvatar(String chatbotDisplayAvatar) {
        this.chatbotDisplayAvatar = chatbotDisplayAvatar;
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

    public List<String> getPreviousSessionIds() {
        return previousSessionIds;
    }

    public void setPreviousSessionIds(List<String> previousSessionIds) {
        this.previousSessionIds = previousSessionIds;
    }
}
