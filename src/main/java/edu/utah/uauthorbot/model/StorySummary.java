package edu.utah.uauthorbot.model;

import java.util.LinkedList;
import java.util.List;

public class StorySummary {
    private String intent;
    private List<String> actions;
    private String lastAction;
    private List<String> storyTargets;


    public StorySummary() {
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public List<String> getActions() {
        if (actions == null)
            actions = new LinkedList<>();
        return actions;
    }

    public void setActions(List<String> actions) {
        this.actions = actions;
    }

    public String getLastAction() {
        return lastAction;
    }

    public void setLastAction(String lastAction) {
        this.lastAction = lastAction;
    }

    public List<String> getStoryTargets() {
        if (storyTargets == null)
            storyTargets = new LinkedList<>();
        return storyTargets;
    }

    public void setStoryTargets(List<String> storyTargets) {
        this.storyTargets = storyTargets;
    }
}
