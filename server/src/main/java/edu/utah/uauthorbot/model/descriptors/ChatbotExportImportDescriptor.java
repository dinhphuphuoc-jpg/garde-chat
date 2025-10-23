package edu.utah.uauthorbot.model.descriptors;

import java.util.ArrayList;
import java.util.List;

public class ChatbotExportImportDescriptor {
    private ChatbotDescriptor chatbot;
    private List<ChatbotMediaDescriptor> mediaList;
    private List<ChatbotKnowledgeDescriptor> knowledgeList;
    private List<AiAssistantDescriptor> aiAssistantList;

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
}
