package edu.utah.uauthorbot.model.openai.chatgpt;

public class ChatCompletionChoice {
    /**
     * This index of this completion in the returned list.
     */
    Integer index;

    /**
     * The  message or delta (when streaming) which was generated
     */
    CompletionMessage message;

    /**
     * The reason why GPT stopped generating, for example "length".
     */
    String finishReason;

    public ChatCompletionChoice() {
    }

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public CompletionMessage getMessage() {
        return message;
    }

    public void setMessage(CompletionMessage message) {
        this.message = message;
    }

    public String getFinishReason() {
        return finishReason;
    }

    public void setFinishReason(String finishReason) {
        this.finishReason = finishReason;
    }
}
