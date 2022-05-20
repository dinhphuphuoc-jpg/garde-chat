package edu.utah.uauthorbot.model.actions;

import edu.utah.uauthorbot.model.events.Event;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class ActionResponse {
    private List<Event> events;
    private List<Map<String, Object>> responses;

    public ActionResponse() {
    }

    public List<Event> getEvents() {
        if (this.events == null)
            this.events = new LinkedList<>();
        return this.events;
    }

    public List<Map<String, Object>> getResponses() {
        if (this.responses == null)
            this.responses = new ArrayList<>();
        return this.responses;
    }

    public void setEvents(List<Event> events) {
        this.events = events;
    }

    public void setResponses(List<Map<String, Object>> responses) {
        this.responses = responses;
    }

    public String toString() {
        return "ActionResponse(events=" + this.getEvents() + ", responses=" + this.getResponses() + ")";
    }
}