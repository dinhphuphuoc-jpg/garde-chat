package edu.utah.uauthorbot.model.descriptors;


import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.enums.OpenaiFilePurpose;



public class ChatbotKnowledgeDescriptor {
    private String id; //UUID that identifies the media id
    private String referenceId;
    private Long chatbotId;
    private String name;
    private String knowledgeText;
    private String openaiFileId;
    private String openaiFileName;
    private OpenaiFilePurpose openaiPurpose; //this should be assistants or assistants_output.
    private Long openaiCreatedAt;
    private Long openaiBytes;
    private Boolean synchronizedWithOpenai;
    private Boolean localOnly;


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
        this.openaiFileName = chatbotKnowledge.getOpenaiFileName();
        this.openaiFileId = chatbotKnowledge.getOpenaiFileId();
        this.openaiPurpose = chatbotKnowledge.getOpenaiPurpose();
        this.openaiCreatedAt = chatbotKnowledge.getOpenaiCreatedAt();
        this.openaiBytes = chatbotKnowledge.getOpenaiBytes();
        this.synchronizedWithOpenai = chatbotKnowledge.getSynchronizedWithOpenai();
        this.localOnly = chatbotKnowledge.getLocalOnly();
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

    public Long getChatbotId() {
        return chatbotId;
    }

    public void setChatbotId(Long chatbotId) {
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

    public String getOpenaiFileId() {
        return openaiFileId;
    }

    public void setOpenaiFileId(String openaiFileId) {
        this.openaiFileId = openaiFileId;
    }

    public String getOpenaiFileName() {
        return openaiFileName;
    }

    public void setOpenaiFileName(String openaiFileName) {
        this.openaiFileName = openaiFileName;
    }

    public OpenaiFilePurpose getOpenaiPurpose() {
        return openaiPurpose;
    }

    public void setOpenaiPurpose(OpenaiFilePurpose openaiPurpose) {
        this.openaiPurpose = openaiPurpose;
    }

    public Long getOpenaiCreatedAt() {
        return openaiCreatedAt;
    }

    public void setOpenaiCreatedAt(Long openaiCreatedAt) {
        this.openaiCreatedAt = openaiCreatedAt;
    }

    public Long getOpenaiBytes() {
        return openaiBytes;
    }

    public void setOpenaiBytes(Long openaiBytes) {
        this.openaiBytes = openaiBytes;
    }

    public Boolean getSynchronizedWithOpenai() {
        return synchronizedWithOpenai;
    }

    public void setSynchronizedWithOpenai(Boolean synchronizedWithOpenai) {
        this.synchronizedWithOpenai = synchronizedWithOpenai;
    }

    public Boolean getLocalOnly() {
        return localOnly;
    }

    public void setLocalOnly(Boolean localOnly) {
        this.localOnly = localOnly;
    }
}
