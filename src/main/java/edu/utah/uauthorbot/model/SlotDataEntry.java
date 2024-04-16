package edu.utah.uauthorbot.model;

public class SlotDataEntry {
    private String name;
    private String value;

    public SlotDataEntry() {
    }

    public SlotDataEntry(String name, String value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
