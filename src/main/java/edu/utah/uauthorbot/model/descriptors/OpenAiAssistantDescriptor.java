package edu.utah.uauthorbot.model.descriptors;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OpenAiAssistantDescriptor {
    private String id;
    private Long chatbotId;
    private String openaiId;
    private String openaiObject;//this should be always set to assistant
    private Long openaiCreatedAt;
    private String openaiName;
    private String openaiModel;
    private String openaiDescription;
    private String openaiInstructions;
    private List<Map<String, String>> openaiTools;
    private List<String> knowledgeReferenceIds;
    private List<String> openaiFileIds;
    private Object openaiMetadata;

    public OpenAiAssistantDescriptor() {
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

    public String getOpenaiModel() {
        return openaiModel;
    }

    public void setOpenaiModel(String openaiModel) {
        this.openaiModel = openaiModel;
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

    public List<Map<String, String>> getOpenaiTools() {
        return openaiTools;
    }

    public void setOpenaiTools(List<Map<String, String>> openaiTools) {
        this.openaiTools = openaiTools;
    }

    public List<String> getKnowledgeReferenceIds() {
        if (this.knowledgeReferenceIds == null)
            this.knowledgeReferenceIds = new ArrayList<>();
        return knowledgeReferenceIds;

    }

    public void setKnowledgeReferenceIds(List<String> knowledgeReferenceIds) {
        this.knowledgeReferenceIds = knowledgeReferenceIds;
    }

    public List<String> getOpenaiFileIds() {
        if (this.openaiFileIds == null)
            this.openaiFileIds = new ArrayList<>();
        return openaiFileIds;
    }

    public void setOpenaiFileIds(List<String> openaiFileIds) {
        this.openaiFileIds = openaiFileIds;
    }

    public Object getOpenaiMetadata() {
        return openaiMetadata;
    }

    public void setOpenaiMetadata(Object openaiMetadata) {
        this.openaiMetadata = openaiMetadata;
    }
}
