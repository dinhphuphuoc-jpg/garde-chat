package edu.utah.uauthorbot.model;

import java.util.*;

public class ChatNode {
    private String id;
    private List<Utterance> utterances;
    private String dataSlotPreCondition;
    private List<String> matchingExamples;
    private boolean startNode;
    private boolean finishNode;


    public ChatNode() {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    public List<Utterance> getUtterances() {
        if (utterances == null)
            utterances = new LinkedList<>();
        return utterances;
    }

    public void addText(String text){
        Utterance utterance = new Utterance("utter_" + UUID.randomUUID(), text);
        this.getUtterances().add(utterance);
    }

    public List<String> getMatchingExamples() {
        if (this.matchingExamples == null)
            this.matchingExamples = new LinkedList<>();
        return matchingExamples;
    }

    public void setUtterances(List<Utterance> utterances) {
        this.utterances = utterances;
    }

    public void setMatchingExamples(List<String> matchingExamples) {
        this.matchingExamples = matchingExamples;
    }

    public void addExample(String text){
        this.getMatchingExamples().add(text);
    }

    public String getDataSlotPreCondition() {
        return dataSlotPreCondition;
    }

    public void setDataSlotPreCondition(String dataSlotPreCondition) {
        this.dataSlotPreCondition = dataSlotPreCondition;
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
}
