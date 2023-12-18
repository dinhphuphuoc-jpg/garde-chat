package edu.utah.uauthorbot.model.descriptors;


import edu.utah.uauthorbot.model.entities.OpenAiAssistant;

import java.util.List;

public class OpenAiAssistantDescriptor {
    private String id;
    private Long chatbotId;
    private String openaiId;
    private String openaiObject;//this should be always set to assistant
    private Long openaiCreatedAt;
    private String openaiName;
    private String openaiDescription;
    private String openaiInstructions;
    private String openaiToolsJson;
    private List<String> openaiFileIds;
    private String openaiMetadataJson;

    public OpenAiAssistantDescriptor() {
    }

    private OpenAiAssistantDescriptor (OpenAiAssistant openAiAssistant) {
        this.id = openAiAssistant.getId();
        this.chatbotId = openAiAssistant.getChatbot().getId();
        this.openaiId = openAiAssistant.getOpenaiId();
        this.openaiObject = openAiAssistant.getOpenaiObject();
        this.openaiCreatedAt = openAiAssistant.getOpenaiCreatedAt();
        this.openaiName = openAiAssistant.getOpenaiName();
        this.openaiDescription = openAiAssistant.getOpenaiDescription();
        this.openaiInstructions = openAiAssistant.getOpenaiInstructions();
        this.openaiToolsJson = openAiAssistant.getOpenaiToolsJson();
        this.openaiFileIds = openAiAssistant.getOpenaiFileIds();
        this.openaiMetadataJson = openAiAssistant.getOpenaiMetadataJson();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getChatbotId() {
        return chatbotId;
    }

    public void setChatbotId(Long chatbotId) {
        this.chatbotId = chatbotId;
    }

    public String getOpenaiId() {
        return openaiId;
    }

    public void setOpenaiId(String openaiId) {
        this.openaiId = openaiId;
    }

    public String getOpenaiObject() {
        return openaiObject;
    }

    public void setOpenaiObject(String openaiObject) {
        this.openaiObject = openaiObject;
    }

    public Long getOpenaiCreatedAt() {
        return openaiCreatedAt;
    }

    public void setOpenaiCreatedAt(Long openaiCreatedAt) {
        this.openaiCreatedAt = openaiCreatedAt;
    }

    public String getOpenaiName() {
        return openaiName;
    }

    public void setOpenaiName(String openaiName) {
        this.openaiName = openaiName;
    }

    public String getOpenaiDescription() {
        return openaiDescription;
    }

    public void setOpenaiDescription(String openaiDescription) {
        this.openaiDescription = openaiDescription;
    }

    public String getOpenaiInstructions() {
        return openaiInstructions;
    }

    public void setOpenaiInstructions(String openaiInstructions) {
        this.openaiInstructions = openaiInstructions;
    }

    public String getOpenaiToolsJson() {
        return openaiToolsJson;
    }

    public void setOpenaiToolsJson(String openaiToolsJson) {
        this.openaiToolsJson = openaiToolsJson;
    }

    public List<String> getOpenaiFileIds() {
        return openaiFileIds;
    }

    public void setOpenaiFileIds(List<String> openaiFileIds) {
        this.openaiFileIds = openaiFileIds;
    }

    public String getOpenaiMetadataJson() {
        return openaiMetadataJson;
    }

    public void setOpenaiMetadataJson(String openaiMetadataJson) {
        this.openaiMetadataJson = openaiMetadataJson;
    }
}
