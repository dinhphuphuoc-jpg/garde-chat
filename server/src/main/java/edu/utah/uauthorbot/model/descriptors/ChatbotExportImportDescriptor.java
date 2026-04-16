package edu.utah.uauthorbot.model.descriptors;

import java.util.ArrayList;
import java.util.List;

public class ChatbotExportImportDescriptor {
    private ChatbotDescriptor chatbot;
    private List<ChatbotMediaDescriptor> mediaList;
    private List<ChatbotKnowledgeDescriptor> knowledgeList;
    private List<AiAssistantDescriptor> aiAssistantList;
    private List<LLMModelConfigDescriptor> llmModelConfigDescriptorList;

    public ChatbotExportImportDescriptor() {
    }

    public ChatbotDescriptor getChatbot() {
        return chatbot;
    }

    public void setChatbot(ChatbotDescriptor chatbot) {
        this.chatbot = chatbot;
    }

    public List<ChatbotMediaDescriptor> getMediaList() {
        return mediaList;
    }

    public void setMediaList(List<ChatbotMediaDescriptor> mediaList) {
        this.mediaList = mediaList;
    }

    public List<ChatbotKnowledgeDescriptor> getKnowledgeList() {
        if (knowledgeList == null)
            knowledgeList = new ArrayList<>();
        return knowledgeList;
    }

    public void setKnowledgeList(List<ChatbotKnowledgeDescriptor> knowledgeList) {
        this.knowledgeList = knowledgeList;
    }

    public List<AiAssistantDescriptor> getAiAssistantList() {
        if (aiAssistantList == null)
            aiAssistantList = new ArrayList<>();
        return aiAssistantList;
    }

    public void setAiAssistantList(List<AiAssistantDescriptor> aiAssistantList) {
        this.aiAssistantList = aiAssistantList;
    }

    public List<LLMModelConfigDescriptor> getLlmModelConfigDescriptorList() {
        if (llmModelConfigDescriptorList == null)
            llmModelConfigDescriptorList = new ArrayList<>();
        return llmModelConfigDescriptorList;
    }

    public void setLlmModelConfigDescriptorList(List<LLMModelConfigDescriptor> llmModelConfigDescriptorList) {
        this.llmModelConfigDescriptorList = llmModelConfigDescriptorList;
    }
}
