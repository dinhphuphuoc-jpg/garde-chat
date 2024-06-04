package edu.utah.uauthorbot.model.openai.chatgpt;

import java.util.Map;

public class OpenAiThread {
    private String id;
    private String object;
    private Long created_at;
    private Map<String, Object> metadata;
    private Map<String, Object> tool_resources;

    public OpenAiThread() {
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

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public Map<String, Object> getTool_resources() {
        return tool_resources;
    }

    public void setTool_resources(Map<String, Object> tool_resources) {
        this.tool_resources = tool_resources;
    }
}
