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
    private Map<String, String> metadata;
    private Object usage;
    private Map<String, String> tool_resources;
    private Long temperature;
    private Long top_p;
    private Integer max_completion_tokens;
    private Integer max_prompt_tokens;
    private Map<String, Object> truncation_strategy;
    private Object incomplete_details;
    private String response_format;
    private String tool_choice;
    private Boolean parallel_tool_calls;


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

    public Map<String, String> getTool_resources() {
        return tool_resources;
    }

    public void setTool_resources(Map<String, String> tool_resources) {
        this.tool_resources = tool_resources;
    }

    public Long getTemperature() {
        return temperature;
    }

    public void setTemperature(Long temperature) {
        this.temperature = temperature;
    }

    public Long getTop_p() {
        return top_p;
    }

    public void setTop_p(Long top_p) {
        this.top_p = top_p;
    }

    public Integer getMax_completion_tokens() {
        return max_completion_tokens;
    }

    public void setMax_completion_tokens(Integer max_completion_tokens) {
        this.max_completion_tokens = max_completion_tokens;
    }

    public Integer getMax_prompt_tokens() {
        return max_prompt_tokens;
    }

    public void setMax_prompt_tokens(Integer max_prompt_tokens) {
        this.max_prompt_tokens = max_prompt_tokens;
    }

    public Map<String, Object> getTruncation_strategy() {
        return truncation_strategy;
    }

    public void setTruncation_strategy(Map<String, Object> truncation_strategy) {
        this.truncation_strategy = truncation_strategy;
    }

    public Object getIncomplete_details() {
        return incomplete_details;
    }

    public void setIncomplete_details(Object incomplete_details) {
        this.incomplete_details = incomplete_details;
    }

    public String getResponse_format() {
        return response_format;
    }

    public void setResponse_format(String response_format) {
        this.response_format = response_format;
    }

    public String getTool_choice() {
        return tool_choice;
    }

    public void setTool_choice(String tool_choice) {
        this.tool_choice = tool_choice;
    }

    public Boolean getParallel_tool_calls() {
        return parallel_tool_calls;
    }

    public void setParallel_tool_calls(Boolean parallel_tool_calls) {
        this.parallel_tool_calls = parallel_tool_calls;
    }
}
