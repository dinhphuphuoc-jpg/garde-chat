package edu.utah.uauthorbot.model;


import java.util.List;

public class NodeTransitionDataSlotOption {
    private String label;
    private List<DataSlotOptionPayload> dataSlotPayloadOptions;
    private List<AlternateLanguageEntry> alternateLanguageArray;
    public NodeTransitionDataSlotOption() {
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public List<DataSlotOptionPayload> getDataSlotPayloadOptions() {
        return dataSlotPayloadOptions;
    }

    public void setDataSlotPayloadOptions(List<DataSlotOptionPayload> dataSlotPayloadOptions) {
        this.dataSlotPayloadOptions = dataSlotPayloadOptions;
    }

    public List<AlternateLanguageEntry> getAlternateLanguageArray() {
        if (alternateLanguageArray == null)
            alternateLanguageArray = new java.util.LinkedList<>();
        return alternateLanguageArray;
    }

    public void setAlternateLanguageArray(List<AlternateLanguageEntry> alternateLanguageArray) {
        if (alternateLanguageArray == null)
            alternateLanguageArray = new java.util.LinkedList<>();
        this.alternateLanguageArray = alternateLanguageArray;
    }
}
