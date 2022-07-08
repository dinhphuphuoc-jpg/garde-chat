package edu.utah.uauthorbot.model.events;

public class SlotEvent extends Event {
    private String name;
    private Object value;

    public SlotEvent(String name, Object value) {
        super("slot");
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public Object getValue() {
        return value;
    }
}
