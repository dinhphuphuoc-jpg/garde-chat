package edu.utah.uauthorbot.model.events;

public class SlotEvent extends Event {
    private String name;
    private String value;

    public SlotEvent(String name, String value) {
        super("slot");
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }
}
