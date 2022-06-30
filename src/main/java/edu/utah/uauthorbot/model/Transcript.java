package edu.utah.uauthorbot.model;

import java.util.LinkedList;
import java.util.List;

public class Transcript {
    private List<ConversationEntry> entries;

    public Transcript() {
    }

    public List<ConversationEntry> getEntries() {
        if (this.entries == null)
            this.entries = new LinkedList<>();
        return entries;
    }

    public void setEntries(List<ConversationEntry> entries) {
        this.entries = entries;
    }
}
