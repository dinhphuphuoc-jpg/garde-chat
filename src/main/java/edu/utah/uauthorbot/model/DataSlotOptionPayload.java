package edu.utah.uauthorbot.model;

public class DataSlotOptionPayload {
    private String dataSlotName;
    private String dataSlotValue;

    public DataSlotOptionPayload() {
    }

    public String getDataSlotName() {
        return dataSlotName;
    }

    public void setDataSlotName(String dataSlotName) {
        this.dataSlotName = dataSlotName;
    }

    public String getDataSlotValue() {
        return dataSlotValue;
    }

    public void setDataSlotValue(String dataSlotValue) {
        this.dataSlotValue = dataSlotValue;
    }
}
