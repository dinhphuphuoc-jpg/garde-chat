package edu.utah.uauthorbot.model.openai.chatgpt;

import java.util.List;
import java.util.Map;

public class ChatCompletionRequest {
    private String model;
    private List<CompletionMessage> messages;
    private List<CompletionFunction> functions;
    private String function_call;
    private Double temperature = 1.0;
    private Double top_p = 1.0;
    private Integer n = 1;
    private Boolean stream = false;
    private String stop = null;
    private Integer max_tokens = 16;
    private Double presence_penalty = 0.0;
    private Double frequency_penalty = 0.0;
    private Map<String, Object> logit_bias = null;
    private String user;

    public ChatCompletionRequest() {
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<CompletionMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<CompletionMessage> messages) {
        this.messages = messages;
    }

    public List<CompletionFunction> getFunctions() {
        return functions;
    }

    public void setFunctions(List<CompletionFunction> functions) {
        this.functions = functions;
    }

    public String getFunction_call() {
        return function_call;
    }

    public void setFunction_call(String function_call) {
        this.function_call = function_call;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getTop_p() {
        return top_p;
    }

    public void setTop_p(Double top_p) {
        this.top_p = top_p;
    }

    public Integer getN() {
        return n;
    }

    public void setN(Integer n) {
        this.n = n;
    }

    public Boolean getStream() {
        return stream;
    }

    public void setStream(Boolean stream) {
        this.stream = stream;
    }

    public String getStop() {
        return stop;
    }

    public void setStop(String stop) {
        this.stop = stop;
    }

    public Integer getMax_tokens() {
        return max_tokens;
    }

    public void setMax_tokens(Integer max_tokens) {
        this.max_tokens = max_tokens;
    }

    public Double getPresence_penalty() {
        return presence_penalty;
    }

    public void setPresence_penalty(Double presence_penalty) {
        this.presence_penalty = presence_penalty;
    }

    public Double getFrequency_penalty() {
        return frequency_penalty;
    }

    public void setFrequency_penalty(Double frequency_penalty) {
        this.frequency_penalty = frequency_penalty;
    }

    public Map<String, Object> getLogit_bias() {
        return logit_bias;
    }

    public void setLogit_bias(Map<String, Object> logit_bias) {
        this.logit_bias = logit_bias;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }
}
