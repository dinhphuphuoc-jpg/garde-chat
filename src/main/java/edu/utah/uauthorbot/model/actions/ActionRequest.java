package edu.utah.uauthorbot.model.actions;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public class ActionRequest {
    @JsonProperty("next_action")
    private String nextAction;
    @JsonProperty("sender_id")
    private String senderId;
    private Tracker tracker;
    private Object domain;
    private String version;

    public ActionRequest() {
    }

    public String getNextAction() {
        return this.nextAction;
    }

    public String getSenderId() {
        return this.senderId;
    }

    public Tracker getTracker() {
        return this.tracker;
    }

    public Object getDomain() {
        return this.domain;
    }

    public String getVersion() {
        return this.version;
    }

    public void setNextAction(String nextAction) {
        this.nextAction = nextAction;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public void setTracker(Tracker tracker) {
        this.tracker = tracker;
    }

    public void setDomain(Object domain) {
        this.domain = domain;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String toString() {
        return "ActionRequest(nextAction=" + this.getNextAction() + ", senderId=" + this.getSenderId() + ", tracker=" + this.getTracker() + ", domain=" + this.getDomain() + ", version=" + this.getVersion() + ")";
    }
}
