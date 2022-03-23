package edu.utah.uauthorbot.model;

import java.util.UUID;

public class NodeTransition {
    private String id;
    private String text;
    private String sourceId;
    private String targetId;


    private NodeTransition() {
    }

    private NodeTransition(String text, String sourceId, String targetId) {
        this.id = UUID.randomUUID().toString();
        this.text = text;
        this.sourceId = sourceId;
        this.targetId = targetId;
    }

    public static NodeTransition nodeTransitionFactory(String text, String sourceId, String targetId) {
        return new NodeTransition(text, sourceId, targetId);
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
}
