package edu.utah.uauthorbot.model.openai.chatgpt;

import org.springframework.data.annotation.LastModifiedBy;

import java.util.Map;

public class OpenAiRunStep {
    private String id;
    private String object;
    private Integer createdAt;
    private String assistantId;
    private String threadId;
    private String runId;
    private RunStepType type;
    private RunStepStatus status;
    private Object stepDetails;
    private Object lastError;
    private Integer expiredAt;
    private Integer cancelledAt;
    private Integer failedAt;
    private Integer completedAt;
    private Map<String, String> metadata;
    private Object usage;

    // Definitions of RunStepType, RunStepStatus, StepDetails, LastError, Usage enums/classes would be here

    public enum RunStepType {
        MESSAGE_CREATION, TOOL_CALLS
    }

    public enum RunStepStatus {
        IN_PROGRESS, CANCELLED, FAILED, COMPLETED, EXPIRED
    }

    public OpenAiRunStep() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getObject() {
        return object;
    }

    public void setObject(String object) {
        this.object = object;
    }

    public Integer getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Integer createdAt) {
        this.createdAt = createdAt;
    }

    public String getAssistantId() {
        return assistantId;
    }

    public void setAssistantId(String assistantId) {
        this.assistantId = assistantId;
    }

    public String getThreadId() {
        return threadId;
    }

    public void setThreadId(String threadId) {
        this.threadId = threadId;
    }

    public String getRunId() {
        return runId;
    }

    public void setRunId(String runId) {
        this.runId = runId;
    }

    public RunStepType getType() {
        return type;
    }

    public void setType(RunStepType type) {
        this.type = type;
    }

    public RunStepStatus getStatus() {
        return status;
    }

    public void setStatus(RunStepStatus status) {
        this.status = status;
    }

    public Object getStepDetails() {
        return stepDetails;
    }

    public void setStepDetails(Object stepDetails) {
        this.stepDetails = stepDetails;
    }

    public Object getLastError() {
        return lastError;
    }

    public void setLastError(Object lastError) {
        this.lastError = lastError;
    }

    public Integer getExpiredAt() {
        return expiredAt;
    }

    public void setExpiredAt(Integer expiredAt) {
        this.expiredAt = expiredAt;
    }

    public Integer getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(Integer cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public Integer getFailedAt() {
        return failedAt;
    }

    public void setFailedAt(Integer failedAt) {
        this.failedAt = failedAt;
    }

    public Integer getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Integer completedAt) {
        this.completedAt = completedAt;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    public Object getUsage() {
        return usage;
    }

    public void setUsage(Object usage) {
        this.usage = usage;
    }
}
