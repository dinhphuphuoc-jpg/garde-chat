package edu.utah.uauthorbot.model.descriptors;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class RegistrationDescriptor {
    /**
     * Required. Represents the Id of the chatbot for what the session is being registered.
     */
    private Long chatbotId;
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

    public RegistrationDescriptor() {
    }

    public Long getChatbotId() {
        return chatbotId;
    }

    public void setChatbotId(Long chatbotId) {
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
}
