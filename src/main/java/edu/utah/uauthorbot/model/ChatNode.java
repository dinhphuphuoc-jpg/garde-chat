package edu.utah.uauthorbot.model;

import java.util.*;

public class ChatNode {
    private String id;
    private String label;
    private boolean startNode;
    private boolean finishNode;
    private boolean llmNode;
    private String llmId;
    private String dataSlotPreCondition;
    private List<Utterance> utterances;
    private List<String> matchingExamples;
    private List<SlotDataEntry> slotDataEntries;


    public ChatNode() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public boolean isStartNode() {
        return startNode;
    }

    public void setStartNode(boolean startNode) {
        this.startNode = startNode;
    }

    public boolean isFinishNode() {
        return finishNode;
    }

    public void setFinishNode(boolean finishNode) {
        this.finishNode = finishNode;
    }

    public boolean isLlmNode() {
        return llmNode;
    }

    public void setLlmNode(boolean llmNode) {
        this.llmNode = llmNode;
    }

    public String getLlmId() {
        return llmId;
    }

    public void setLlmId(String llmId) {
        this.llmId = llmId;
    }

    public String getDataSlotPreCondition() {
        return dataSlotPreCondition;
    }

    public void setDataSlotPreCondition(String dataSlotPreCondition) {
        this.dataSlotPreCondition = dataSlotPreCondition;
    }

    public List<Utterance> getUtterances() {
        if (utterances == null)
            utterances = new LinkedList<>();
        return utterances;
    }

    public void setUtterances(List<Utterance> utterances) {
        this.utterances = utterances;
    }

    public List<String> getMatchingExamples() {
        if (matchingExamples == null)
            matchingExamples = new LinkedList<>();
        return matchingExamples;
    }

    public void setMatchingExamples(List<String> matchingExamples) {
        this.matchingExamples = matchingExamples;
    }

    public List<SlotDataEntry> getSlotDataEntries() {
        if (slotDataEntries == null)
            slotDataEntries = new LinkedList<>();
        return slotDataEntries;
    }

    public void setSlotDataEntries(List<SlotDataEntry> slotDataEntries) {
        this.slotDataEntries = slotDataEntries;
    }
}
