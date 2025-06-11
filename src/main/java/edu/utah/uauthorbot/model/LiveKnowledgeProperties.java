package edu.utah.uauthorbot.model;

public class LiveKnowledgeProperties {
    private ApiRequestInput apiRequestInput;
    private Long maxAgeMinutes;
    private boolean sessionSpecific;

    public LiveKnowledgeProperties() {
    }

    public ApiRequestInput getApiRequestInput() {
        return apiRequestInput;
    }

    public void setApiRequestInput(ApiRequestInput apiRequestInput) {
        this.apiRequestInput = apiRequestInput;
    }

    public Long getMaxAgeMinutes() {
        return maxAgeMinutes;
    }

    public void setMaxAgeMinutes(Long maxAgeMinutes) {
        this.maxAgeMinutes = maxAgeMinutes;
    }

    public boolean isSessionSpecific() {
        return sessionSpecific;
    }

    public void setSessionSpecific(boolean sessionSpecific) {
        this.sessionSpecific = sessionSpecific;
    }
}
