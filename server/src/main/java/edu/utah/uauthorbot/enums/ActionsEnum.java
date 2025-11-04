package edu.utah.uauthorbot.enums;

public enum ActionsEnum {
    GOODBYE("utter_goodbye"),
    ;

    private String utterance;

    ActionsEnum(String utterance) {
        this.utterance = utterance;
    }

    public String getUtterance() {
        return utterance;
    }
}
