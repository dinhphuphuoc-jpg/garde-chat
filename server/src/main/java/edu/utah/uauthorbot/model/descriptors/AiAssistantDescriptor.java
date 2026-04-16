package edu.utah.uauthorbot.model.descriptors;


import edu.utah.uauthorbot.model.AiAssistantParameters;

import java.util.ArrayList;
import java.util.List;

public class AiAssistantDescriptor {
    private String id;
    private String chatbotId;
    private String name;
    private String llmModelConfigName;
    private String description;
    private String instructions;
    private List<String> knowledgeReferenceIds;
    private AiAssistantParameters parameters;
    private boolean isEnabled;

    public AiAssistantDescriptor() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getChatbotId() {
        return chatbotId;
    }

    public void setChatbotId(String chatbotId) {
        this.chatbotId = chatbotId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLlmModelConfigName() {
        return llmModelConfigName;
    }

    public void setLlmModelConfigName(String llmModelConfigName) {
        this.llmModelConfigName = llmModelConfigName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }


    public List<String> getKnowledgeReferenceIds() {
        if (this.knowledgeReferenceIds == null)
            this.knowledgeReferenceIds = new ArrayList<>();
        return knowledgeReferenceIds;

    }

    public void setKnowledgeReferenceIds(List<String> knowledgeReferenceIds) {
        this.knowledgeReferenceIds = knowledgeReferenceIds;
    }

    public AiAssistantParameters getParameters() {
        return parameters;
    }

    public void setParameters(AiAssistantParameters parameters) {
        this.parameters = parameters;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }
}
