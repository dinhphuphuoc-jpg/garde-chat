package edu.utah.uauthorbot.model.openai.chatgpt;

import edu.utah.uauthorbot.model.openai.chatgpt.enums.RunStatus;

import java.util.List;
import java.util.Map;

public class OpenAiRun {
    private String id;
    private String object;
    private Integer created_at;
    private String thread_id;
    private String assistant_id;
    private RunStatus status;
    private Object required_action;
    private Object last_error;
    private Integer expires_at;
    private Integer started_at;
    private Integer cancelled_at;
    private Integer failed_at;
    private Integer completed_at;
    private String model;
    private String instructions;
    private List<Object> tools;
    private List<String> file_ids;
    private Map<String, String> metadata;
    private Object usage;

    public OpenAiRun() {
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

    public Integer getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Integer created_at) {
        this.created_at = created_at;
    }

    public String getThread_id() {
        return thread_id;
    }

    public void setThread_id(String thread_id) {
        this.thread_id = thread_id;
    }

    public String getAssistant_id() {
        return assistant_id;
    }

    public void setAssistant_id(String assistant_id) {
        this.assistant_id = assistant_id;
    }

    public RunStatus getStatus() {
        return status;
    }

    public void setStatus(RunStatus status) {
        this.status = status;
    }

    public Object getRequired_action() {
        return required_action;
    }

    public void setRequired_action(Object required_action) {
        this.required_action = required_action;
    }

    public Object getLast_error() {
        return last_error;
    }

    public void setLast_error(Object last_error) {
        this.last_error = last_error;
    }

    public Integer getExpires_at() {
        return expires_at;
    }

    public void setExpires_at(Integer expires_at) {
        this.expires_at = expires_at;
    }

    public Integer getStarted_at() {
        return started_at;
    }

    public void setStarted_at(Integer started_at) {
        this.started_at = started_at;
    }

    public Integer getCancelled_at() {
        return cancelled_at;
    }

    public void setCancelled_at(Integer cancelled_at) {
        this.cancelled_at = cancelled_at;
    }

    public Integer getFailed_at() {
        return failed_at;
    }

    public void setFailed_at(Integer failed_at) {
        this.failed_at = failed_at;
    }

    public Integer getCompleted_at() {
        return completed_at;
    }

    public void setCompleted_at(Integer completed_at) {
        this.completed_at = completed_at;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public List<Object> getTools() {
        return tools;
    }

    public void setTools(List<Object> tools) {
        this.tools = tools;
    }

    public List<String> getFile_ids() {
        return file_ids;
    }

    public void setFile_ids(List<String> file_ids) {
        this.file_ids = file_ids;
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
