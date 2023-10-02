package edu.utah.uauthorbot.model.openai.langchain;

public class LocalCompletionResponse {
    private String completionAnswer;

    public LocalCompletionResponse() {
    }

    public String getCompletionAnswer() {
        return completionAnswer;
    }

    public void setCompletionAnswer(String completionAnswer) {
        this.completionAnswer = completionAnswer;
    }
}
