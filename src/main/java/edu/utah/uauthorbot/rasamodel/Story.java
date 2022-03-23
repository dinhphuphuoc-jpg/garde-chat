package edu.utah.uauthorbot.rasamodel;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class Story implements IRasaBaseModel{
    private String story;
    private List<Step> steps;
    private String metadataGroup;
    private String inboundCheckpoint;
    private String outboundCheckpoint;

    @Override
    public String toYaml() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("- story: " + story);
        sb.append("\n");
        sb.append("  steps:");

        if (inboundCheckpoint != null) {
            sb.append("\n");
            sb.append("  - checkpoint: " + inboundCheckpoint);
        }

        for (Step step : getSteps()) {
            sb.append(step.toYaml());
        }

        if (outboundCheckpoint != null) {
            sb.append("\n");
            sb.append("  - checkpoint: " + outboundCheckpoint);
        }

        if (metadataGroup != null && metadataGroup.length() > 0) {
            sb.append("\n");
            sb.append("  metadata:");
            sb.append("\n");
            sb.append("    group: " + metadataGroup);
        }
        return sb.toString();
    }

    public String getStory() { return story; }

    public void setStory(String value) { this.story = value; }

    public List<Step> getSteps() {
        if (steps == null)
            steps = new LinkedList<>();
        return steps;
    }

    public String getMetadataGroup() {
        return metadataGroup;
    }

    public void setMetadataGroup(String metadataGroup) {
        this.metadataGroup = metadataGroup;
    }

    public String getInboundCheckpoint() {
        return inboundCheckpoint;
    }

    public void setInboundCheckpoint(String inboundCheckpoint) {
        this.inboundCheckpoint = inboundCheckpoint;
    }

    public String generateIfNeededAndGetInboundCheckpoint() {
        if (this.inboundCheckpoint == null)
            this.inboundCheckpoint = "checkpoint_" + UUID.randomUUID();
        return this.inboundCheckpoint;
    }

    public void setOutboundCheckpoint(String outboundCheckpoint) {
        this.outboundCheckpoint = outboundCheckpoint;
    }
}
