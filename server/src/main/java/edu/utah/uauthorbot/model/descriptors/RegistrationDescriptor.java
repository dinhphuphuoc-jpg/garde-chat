package edu.utah.uauthorbot.model.descriptors;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class  RegistrationDescriptor {
    /**
     * Required. Represents the Id (url id) of the chatbot for what the session is being registered.
     */
    private String chatbotId;
    /**
     * Optional. Represents a session ID for the session being registered. If not informed the server will generate a
     * sessionId automatically.
     */
    private String sessionId;
    /**
     * Optional. Indicates the initial value for the chatbot. So the chatbot can know some information about the user
     * e.g. (name, date of birth, address)
     */
    private Map<String, Object> initialData;
    /**
     * Optional. Indicates that the chatbot session can only start or have interaction after the start date. If no start
     * date is indicated, the chatbot session can start at anytime.
     */
    private Date startBy;
    /**
     * Optional. Indicates that the chatbot session will not carry conversations after the finish date.
     * If no finish date is indicated, the chatbot session can can proceed indefinitely.
     */
    private Date finishBy;
    /**
     * Optional. Indicates what is the initial intent, so the chatbot client (e.g. chatwidget) can trigger the initial
     * intent on the user's behalf for a more precise conversation
     */
    private String initialIntent;
    /**
     * Optional. Indicates the callback rest service that should be called when the chatbot session is finished
     */
    private String callbackUrl;

    /**
     * Optional. Indicates if the session should be persisted on a SFTP site when closed. A SFTP server must be set on the chatbot properties for this to work.
     */
    private boolean persistViaSftpWhenClosed;

    /**
     * Boolean flag indicating whether mapped transition inputs are allowed for this chatbot session. Mapped transitions allow the user to type 1, for button 1, 2 for button 2 and so on..
     */
    private Boolean allowMappedTransitionInput;

    /**
     * Boolean flag indicating whether the offer mapped transitions input utterance is enabled. If set to true, every time the bot answers the user it sends an extra ulterance saying the transition options. For instance "Press 1 for Yes, Press 2 for No
     */
    private Boolean offerMappedTransitionsInputUtterance;

    /**
     * Optional. Indicates what is the user display avatar. If not informed a default will be displayed on the
     * chatbot widget. The format can be a base64 encoded image or an image URL.
     */
    private String userDisplayAvatar;

    /**
     * Optional. Indicates what the chat display avatar. If not informed a default will be displayed on the
     * chatbot widget. The format can be a base64 encoded image or an image URL.
     */
    private String chatbotDisplayAvatar;


    /**
     * Optional. Indicates what is the user display name (e.g. first name, or nickname).
     * If not informed, a default "You" will be displayed on the chatbot widget.
     */
    private String userDisplayName;

    /**
     * Optional. Indicates what is the chatbot display name (e.g. GIA - Genetic Information Assistant.).
     * If not informed, a default "Chatbot" will be displayed on the chatbot widget.
     */
    private String chatbotDisplayName;

    private String[] previousSessionIds;

    private String createSessionSecret;

    private String label;

    /**
     * Optional. Profile indicates what profile the chatbot session will run, some option buttons may only appear
     * under certain profiles. */
    private String profile;

    /**
     * If a SMS phone number is provided and a twilio account is present for the chatbot, the system will automatically start
     * a chatbot session message with the user via phone number. The system will send the initial SMS to the user by
     * the startBy property, if the startBy property is not present, the system will send an SMS to the user within the minute
     * of registring a chatbot session
     */
    private String smsPhoneNumber;

    public RegistrationDescriptor() {
    }

    public String getChatbotId() {
        return chatbotId;
    }

    public void setChatbotId(String chatbotId) {
        this.chatbotId = chatbotId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Map<String, Object> getInitialData() {
        if (this.initialData == null)
            this.initialData = new HashMap<>();
        return initialData;
    }

    public void setInitialData(Map<String, Object> initialData) {
        this.initialData = initialData;
    }

    public Date getStartBy() {
        return startBy;
    }

    public void setStartBy(Date startBy) {
        this.startBy = startBy;
    }

    public Date getFinishBy() {
        return finishBy;
    }

    public void setFinishBy(Date finishBy) {
        this.finishBy = finishBy;
    }

    public String getInitialIntent() {
        return initialIntent;
    }

    public void setInitialIntent(String initialIntent) {
        this.initialIntent = initialIntent;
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

    public String getUserDisplayAvatar() {
        return userDisplayAvatar;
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

    public String getCreateSessionSecret() {
        return createSessionSecret;
    }

    public void setCreateSessionSecret(String createSessionSecret) {
        this.createSessionSecret = createSessionSecret;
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

    public String[] getPreviousSessionIds() {
        return previousSessionIds;
    }

    public void setPreviousSessionIds(String[] previousSessionIds) {
        this.previousSessionIds = previousSessionIds;
    }

    public String getSmsPhoneNumber() {
        return smsPhoneNumber;
    }

    public void setSmsPhoneNumber(String smsPhoneNumber) {
        this.smsPhoneNumber = smsPhoneNumber;
    }
}
