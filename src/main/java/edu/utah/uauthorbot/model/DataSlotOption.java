package edu.utah.uauthorbot.model;

import java.util.LinkedList;
import java.util.List;

public class DataSlotOption {
    private String label;
    private String value;

    private List<AlternateLanguageEntry> alternateLanguageLabelArray;

    public DataSlotOption() {
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public List<AlternateLanguageEntry> getAlternateLanguageLabelArray() {
        if (alternateLanguageLabelArray == null)
            alternateLanguageLabelArray = new LinkedList<>();
        return alternateLanguageLabelArray;
    }

    public void setAlternateLanguageLabelArray(List<AlternateLanguageEntry> alternateLanguageLabelArray) {
        this.alternateLanguageLabelArray = alternateLanguageLabelArray;
    }
}
