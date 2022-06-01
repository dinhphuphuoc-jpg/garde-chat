package edu.utah.uauthorbot.model;

import javax.persistence.*;

public class DataSlot {
    private String name;
    private DataType dataType;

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
}


enum DataType {
    BOOLEAN,
    TEXT,
    NUMERIC,
}


