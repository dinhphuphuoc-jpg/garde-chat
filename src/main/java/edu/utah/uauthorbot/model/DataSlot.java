package edu.utah.uauthorbot.model;


import edu.utah.uauthorbot.model.enums.DataType;

public class DataSlot {
    private String name;
    private DataType dataType;
    private String initialValue;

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
}


