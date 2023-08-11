package edu.utah.uauthorbot.model.openai.chatgpt;

public class CompletionMessage {
    private String role;
    private String content;
    private String name;
    private Object function_call = null;

    public CompletionMessage() {
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Object getFunction_call() {
        return function_call;
    }

    public void setFunction_call(Object function_call) {
        this.function_call = function_call;
    }
}
