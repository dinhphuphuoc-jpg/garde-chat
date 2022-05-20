package edu.utah.uauthorbot.model.events;

public class ResetSlotsEvent extends Event {
    public ResetSlotsEvent(String name, String value) {
        super("reset_slots");
    }
}
