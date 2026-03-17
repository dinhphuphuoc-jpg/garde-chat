package edu.utah.uauthorbot.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.LinkedList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatNode {
    private String id;
    private String uuid;
    private String label;
    private boolean callbackTriggerNode;
    private Integer triggerNodeDelay;
    private boolean startNode;
    private boolean finishNode;
    private boolean decisionNode;
    private boolean aiAssistantNode;
    private boolean useConversationHistory;
    private String aiAssistantName;
    private String dataSlotPreCondition;
    private List<Utterance> utterances;
    private List<String> matchingExamples;
    private List<ParamEntry> slotDataEntries;
    private String additionalInstructions;


    public ChatNode() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public boolean isCallbackTriggerNode() {
        return callbackTriggerNode;
    }

    public void setCallbackTriggerNode(boolean callbackTriggerNode) {
        this.callbackTriggerNode = callbackTriggerNode;
    }

    public Integer getTriggerNodeDelay() {
        return triggerNodeDelay;
    }

    public void setTriggerNodeDelay(Integer triggerNodeDelay) {
        this.triggerNodeDelay = triggerNodeDelay;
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

    public boolean isAiAssistantNode() {
        return aiAssistantNode;
    }

    public void setAiAssistantNode(boolean aiAssistantNode) {
        this.aiAssistantNode = aiAssistantNode;
    }

    public boolean isUseConversationHistory() {
        return useConversationHistory;
    }

    public void setUseConversationHistory(boolean useConversationHistory) {
        this.useConversationHistory = useConversationHistory;
    }

    public boolean isDecisionNode() {
        return decisionNode;
    }

    public void setDecisionNode(boolean decisionNode) {
        this.decisionNode = decisionNode;
    }

    public String getAiAssistantName() {
        return aiAssistantName;
    }

    public void setAiAssistantName(String aiAssistantName) {
        this.aiAssistantName = aiAssistantName;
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

    public List<ParamEntry> getSlotDataEntries() {
        if (slotDataEntries == null)
            slotDataEntries = new LinkedList<>();
        return slotDataEntries;
    }

    public void setSlotDataEntries(List<ParamEntry> slotDataEntries) {
        this.slotDataEntries = slotDataEntries;
    }

    public String getAdditionalInstructions() {
        return additionalInstructions;
    }

    public void setAdditionalInstructions(String additionalInstructions) {
        this.additionalInstructions = additionalInstructions;
    }
}
