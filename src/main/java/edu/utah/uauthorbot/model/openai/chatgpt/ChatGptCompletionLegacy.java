package edu.utah.uauthorbot.model.openai.chatgpt;

public class ChatGptCompletionLegacy {
    private String model;
    private String prompt;
    private String suffix = null;
    private Integer max_tokens = 16;
    private Double temperature = 1.0;
    private Double top_p = 1.0;
    private Integer n = 1;
    private Boolean stream = false;
    private Integer logprobs = null;
    private Boolean echo = false;
    private String stop= null;
    private Double presence_penalty = 0.0;
    private Double frequency_penalty = 0.0;
    private Integer best_of = 1;
//    private Map<String, Object> logit_bias = null;
    private String user = null;

    public ChatGptCompletionLegacy() {
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getSuffix() {
        return suffix;
    }

    public void setSuffix(String suffix) {
        this.suffix = suffix;
    }

    public Integer getMax_tokens() {
        return max_tokens;
    }

    public void setMax_tokens(Integer max_tokens) {
        this.max_tokens = max_tokens;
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

    public Integer getLogprobs() {
        return logprobs;
    }

    public void setLogprobs(Integer logprobs) {
        this.logprobs = logprobs;
    }

    public Boolean getEcho() {
        return echo;
    }

    public void setEcho(Boolean echo) {
        this.echo = echo;
    }

    public String getStop() {
        return stop;
    }

    public void setStop(String stop) {
        this.stop = stop;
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

    public Integer getBest_of() {
        return best_of;
    }

    public void setBest_of(Integer best_of) {
        this.best_of = best_of;
    }

//    public Map<String, Object> getLogit_bias() {
//        return logit_bias;
//    }
//
//    public void setLogit_bias(Map<String, Object> logit_bias) {
//        this.logit_bias = logit_bias;
//    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }
}
