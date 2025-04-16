package edu.utah.uauthorbot.model;


import edu.utah.uauthorbot.model.enums.DataType;

public class DataSlot {
    private String name;
    private DataType dataType;
    private String initialValue;
    private String description;

    public DataSlot() {
    }

    public DataType getDataType() {
        return dataType;
    }

    public void setDataType(DataType dataType) {
        this.dataType = dataType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInitialValue() {
        if (this.initialValue == null) {
            return "";
        }
        return initialValue;
    }

    public void setInitialValue(String initialValue) {
        this.initialValue = initialValue;
    }

    public String getDescription() {
        if (this.description == null) {
            description = "";
        }
        return description;
    }

    public void setDescription(String description) {
        if (description == null) {
            this.description = "";
            return;
        }
        this.description = description;
    }
}


