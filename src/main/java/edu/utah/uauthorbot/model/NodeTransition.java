package edu.utah.uauthorbot.model;

import java.util.LinkedList;
import java.util.List;

public class NodeTransition {
    private String id;
    private String text;
    private List<AlternateLanguageEntry> alternateLanguageLabelArray;
    private String sourceId;
    private String targetId;
    private boolean passThroughTransition;
    private Integer sequence;
    private String profile;
    private String dataSlot;
    private List<DataSlotOption> dataSlotOptions;
    private boolean allowFreeTextEntry;

    private NodeTransition() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<AlternateLanguageEntry> getAlternateLanguageLabelArray() {
        if (alternateLanguageLabelArray == null)
            alternateLanguageLabelArray = new LinkedList<>();
        return alternateLanguageLabelArray;
    }

    public void setAlternateLanguageLabelArray(List<AlternateLanguageEntry> alternateLanguageLabelArray) {
        this.alternateLanguageLabelArray = alternateLanguageLabelArray;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    public Integer getSequence() {
        return sequence;
    }

    public void setSequence(Integer sequence) {
        this.sequence = sequence;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getDataSlot() {
        return dataSlot;
    }

    public void setDataSlot(String dataSlot) {
        this.dataSlot = dataSlot;
    }

    public List<DataSlotOption> getDataSlotOptions() {
        if (dataSlotOptions == null)
            dataSlotOptions = new LinkedList<>();
        return dataSlotOptions;
    }

    public boolean isPassThroughTransition() {
        return passThroughTransition;
    }

    public void setPassThroughTransition(boolean passThroughTransition) {
        this.passThroughTransition = passThroughTransition;
    }

    public void setDataSlotOptions(List<DataSlotOption> dataSlotOptions) {
        this.dataSlotOptions = dataSlotOptions;
    }

    public boolean isAllowFreeTextEntry() {
        return allowFreeTextEntry;
    }

    public void setAllowFreeTextEntry(boolean allowFreeTextEntry) {
        this.allowFreeTextEntry = allowFreeTextEntry;
    }
}
