package edu.utah.uauthorbot.model;

public class AiAssistantParameters {
    private Double temperature;
    private Double topP;
    private Integer maxMessagesHx;

    public AiAssistantParameters() {
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getTopP() {
        return topP;
    }

    public void setTopP(Double topP) {
        this.topP = topP;
    }

    public Integer getMaxMessagesHx() {
        return maxMessagesHx;
    }

    public void setMaxMessagesHx(Integer maxMessagesHx) {
        this.maxMessagesHx = maxMessagesHx;
    }
}
