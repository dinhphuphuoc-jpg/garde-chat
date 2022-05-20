package edu.utah.uauthorbot.model.actions;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public class Tracker {
    @JsonProperty("sender_id")
    private String senderId;
    private Map<String, Object> slots;
    @JsonProperty("latest_message")
    private Map<String, Object> latestMessage;
    @JsonProperty("latest_event_time")
    private Double latestEventTime;
    @JsonProperty("followup_action")
    private Object followupAction;
    @JsonProperty("paused")
    private boolean paused;
    private List<Object> events;
    @JsonProperty("latest_input_channel")
    private String latestInputChannel;
    @JsonProperty("active_loop")
    private Map<String, Object> activeLoop;
    @JsonProperty("latest_action")
    private Map<String, Object> latestAction;
    @JsonProperty("latest_action_name")
    private String latestActionName;


    public Tracker() {
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public Map<String, Object> getSlots() {
        return slots;
    }

    public void setSlots(Map<String, Object> slots) {
        this.slots = slots;
    }

    public Map<String, Object> getLatestMessage() {
        return latestMessage;
    }

    public void setLatestMessage(Map<String, Object> latestMessage) {
        this.latestMessage = latestMessage;
    }

    public Double getLatestEventTime() {
        return latestEventTime;
    }

    public void setLatestEventTime(Double latestEventTime) {
        this.latestEventTime = latestEventTime;
    }

    public Object getFollowupAction() {
        return followupAction;
    }

    public void setFollowupAction(Object followupAction) {
        this.followupAction = followupAction;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public List<Object> getEvents() {
        return events;
    }

    public void setEvents(List<Object> events) {
        this.events = events;
    }

    public String getLatestInputChannel() {
        return latestInputChannel;
    }

    public void setLatestInputChannel(String latestInputChannel) {
        this.latestInputChannel = latestInputChannel;
    }

    public Map<String, Object> getActiveLoop() {
        return activeLoop;
    }

    public void setActiveLoop(Map<String, Object> activeLoop) {
        this.activeLoop = activeLoop;
    }

    public Map<String, Object> getLatestAction() {
        return latestAction;
    }

    public void setLatestAction(Map<String, Object> latestAction) {
        this.latestAction = latestAction;
    }

    public String getLatestActionName() {
        return latestActionName;
    }

    public void setLatestActionName(String latestActionName) {
        this.latestActionName = latestActionName;
    }
}
