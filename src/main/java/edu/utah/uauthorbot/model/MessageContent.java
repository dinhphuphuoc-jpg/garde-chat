package edu.utah.uauthorbot.model;

import java.util.HashMap;
import java.util.Map;

public class MessageContent implements IMessageContent{
    private String text;
    private String image;
    private String payload;
    private YoutubeVideo youtubeVideo;
    private Map<String, Object> llmMetadata;

    public MessageContent() {
    }

    public MessageContent(String text) {
        this.text = text;
    }

    public MessageContent(String text, String payload) {
        this.text = text;
        this.payload = payload;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public YoutubeVideo getYoutubeVideo() {
        return youtubeVideo;
    }

    public void setYoutubeVideo(YoutubeVideo youtubeVideo) {
        this.youtubeVideo = youtubeVideo;
    }

    public void setLlmMetadata(LlmResponse llmResponse) {
        if (llmResponse == null) {
            return;
        }
        this.llmMetadata = new HashMap<>();
        if (llmResponse.getAssistantId() != null) {
            this.llmMetadata.put("assistantId", llmResponse.getAssistantId());
        }
        this.llmMetadata.put("modelName", llmResponse.getModelName());
        this.llmMetadata.put("responseTimeMs", llmResponse.getResponseTimeMs());
        this.llmMetadata.put("error", llmResponse.getError());
        this.llmMetadata.put("inputTokenCount", llmResponse.getInputTokenCount());
        this.llmMetadata.put("outputTokenCount", llmResponse.getOutputTokenCount());
    }

    public Map<String, Object> getLlmMetadata() {
        return llmMetadata;
    }

}
