package edu.utah.uauthorbot.model.events;

public class FollowUpEvent extends Event {
    private String name;

    public FollowUpEvent(String name) {
        super("followup");
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
