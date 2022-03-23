package edu.utah.uauthorbot.model;

public class Utterance {
    private String id;
    private String utteranceText;

    public Utterance() {
    }

    public Utterance(String id, String utteranceText) {
        this.id = id;
        this.utteranceText = utteranceText;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUtteranceText() {
        return utteranceText;
    }

    public void setUtteranceText(String utteranceText) {
        this.utteranceText = utteranceText;
    }
}
