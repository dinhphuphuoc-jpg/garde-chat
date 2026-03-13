package edu.utah.uauthorbot.model.descriptors;


import edu.utah.uauthorbot.model.ApiRequestInput;
import edu.utah.uauthorbot.model.LiveKnowledgeProperties;
import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.enums.ContentSearchType;
import edu.utah.uauthorbot.model.enums.KnowledgeType;


public class ChatbotKnowledgeDescriptor {
    private String id; //UUID that identifies the media id
    private String referenceId;
    private String chatbotId;
    private String name;
    private String knowledgeText;
    private KnowledgeType knowledgeType;
    private ContentSearchType contentSearchType;
    private LiveKnowledgeProperties liveKnowledgeProperties;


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

        this.knowledgeType = chatbotKnowledge.getKnowledgeType();
        if (this.knowledgeType == null)
            this.knowledgeType = KnowledgeType.STATIC;
        this.contentSearchType = chatbotKnowledge.getContentSearchType();
        this.liveKnowledgeProperties = chatbotKnowledge.getLiveKnowledgeProperties();
        if (this.liveKnowledgeProperties == null) {
            this.liveKnowledgeProperties = new LiveKnowledgeProperties();
            this.liveKnowledgeProperties.setMaxAgeMinutes(0l);
            this.liveKnowledgeProperties.setApiRequestInput(new ApiRequestInput());
        }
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

    public KnowledgeType getKnowledgeType() {
        return knowledgeType;
    }

    public void setKnowledgeType(KnowledgeType knowledgeType) {
        this.knowledgeType = knowledgeType;
    }

    public ContentSearchType getContentSearchType() {
        return contentSearchType;
    }

    public void setContentSearchType(ContentSearchType contentSearchType) {
        this.contentSearchType = contentSearchType;
    }

    public LiveKnowledgeProperties getLiveKnowledgeProperties() {
        return liveKnowledgeProperties;
    }

    public void setLiveKnowledgeProperties(LiveKnowledgeProperties liveKnowledgeProperties) {
        this.liveKnowledgeProperties = liveKnowledgeProperties;
    }
}
