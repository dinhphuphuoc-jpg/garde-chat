package edu.utah.uauthorbot.model;

public class SessionRegister {
    private String initialIntent;
    private String label;
    private String profile;
    private String userDisplayAvatar;
    private String chatbotDisplayAvatar;
    private String userDisplayName;
    private String chatbotDisplayName;
    private String callbackUrl;
    private boolean persistViaSftpWhenClosed;
    private Boolean allowMappedTransitionInput;
    private Boolean offerMappedTransitionsInputUtterance;


    public SessionRegister() {
    }

    public String getInitialIntent() {
        return initialIntent;
    }

    public void setInitialIntent(String initialIntent) {
        this.initialIntent = initialIntent;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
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

    public void setChatbotDisplayAvatar(String chatbotDisplayAvatar) {
        this.chatbotDisplayAvatar = chatbotDisplayAvatar;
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

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public boolean isPersistViaSftpWhenClosed() {
        return persistViaSftpWhenClosed;
    }

    public void setPersistViaSftpWhenClosed(boolean persistViaSftpWhenClosed) {
        this.persistViaSftpWhenClosed = persistViaSftpWhenClosed;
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
}
