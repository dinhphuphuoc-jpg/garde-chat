package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.DataSlot;

import java.util.List;

public class EntityDetectionRequestDescriptor {
    private String text;
    private List<DataSlot> dataDictionary;
    private String llmConfigName;
    private Double topP;
    private Double temperature;


    public EntityDetectionRequestDescriptor() {
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<DataSlot> getDataDictionary() {
        return dataDictionary;
    }

    public void setDataDictionary(List<DataSlot> dataDictionary) {
        this.dataDictionary = dataDictionary;
    }

    public String getLlmConfigName() {
        return llmConfigName;
    }

    public void setLlmConfigName(String llmConfigName) {
        this.llmConfigName = llmConfigName;
    }

    public Double getTopP() {
        return topP;
    }

    public void setTopP(Double topP) {
        this.topP = topP;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }
}
