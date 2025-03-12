package edu.utah.uauthorbot.model.descriptors;


import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;



public class ChatbotKnowledgeDescriptor {
    private String id; //UUID that identifies the media id
    private String referenceId;
    private String chatbotId;
    private String name;
    private String knowledgeText;


    public ChatbotKnowledgeDescriptor() {
    }

    public ChatbotKnowledgeDescriptor(ChatbotKnowledge chatbotKnowledge, boolean addText) {
        this.id = chatbotKnowledge.getId();
        this.chatbotId = chatbotKnowledge.getChatbot().getId();
        this.name = chatbotKnowledge.getName();
        if (addText)
            this.knowledgeText = chatbotKnowledge.getKnowledgeText();
        else
            this.knowledgeText = "";

        this.referenceId = chatbotKnowledge.getReferenceId();
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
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

    public String getKnowledgeText() {
        return knowledgeText;
    }

    public void setKnowledgeText(String knowledgeText) {
        this.knowledgeText = knowledgeText;
    }

}
