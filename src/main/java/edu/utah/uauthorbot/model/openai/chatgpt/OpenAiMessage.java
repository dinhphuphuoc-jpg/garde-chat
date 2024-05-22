package edu.utah.uauthorbot.model.openai.chatgpt;

import java.util.List;
import java.util.Map;

public class OpenAiMessage {
    private String id;
    private String object;
    private Long created_at;
    private String thread_id;
    private String role;
    private List<OpenAiMessageContent> content;
    private String assistant_id;
    private String run_id;
    private List<String> file_ids;
    private Map<String, Object> metadata;
    private List<String> attachments;


    public OpenAiMessage() {
        this.object = "thread.message";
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

    public Long getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Long created_at) {
        this.created_at = created_at;
    }

    public String getThread_id() {
        return thread_id;
    }

    public void setThread_id(String thread_id) {
        this.thread_id = thread_id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<OpenAiMessageContent> getContent() {
        return content;
    }

    public void setContent(List<OpenAiMessageContent> content) {
        this.content = content;
    }

    public String getAssistant_id() {
        return assistant_id;
    }

    public void setAssistant_id(String assistant_id) {
        this.assistant_id = assistant_id;
    }

    public String getRun_id() {
        return run_id;
    }

    public void setRun_id(String run_id) {
        this.run_id = run_id;
    }

    public List<String> getFile_ids() {
        return file_ids;
    }

    public void setFile_ids(List<String> file_ids) {
        this.file_ids = file_ids;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public List<String> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<String> attachments) {
        this.attachments = attachments;
    }
}
