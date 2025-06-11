
package edu.utah.uauthorbot.model.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "live_knowledge")
public class LiveKnowledgeInstance {
    @Id
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_knowledge_id",
            foreignKey = @ForeignKey(name = "FK_chatbot_knowledge", foreignKeyDefinition=""))
    ChatbotKnowledge chatbotKnowledge;

    @Column
    private String chatbotSessionId;

    @Column
    private long createTs;

    @Column
    private long obsoleteTs;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean obsolete;

    @Column(columnDefinition="TEXT")
    private String knowledgeContentText;

    @Column(columnDefinition="TEXT")
    private String embeddingsIdList;

    public LiveKnowledgeInstance() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ChatbotKnowledge getChatbotKnowledge() {
        return chatbotKnowledge;
    }

    public void setChatbotKnowledge(ChatbotKnowledge chatbotKnowledge) {
        this.chatbotKnowledge = chatbotKnowledge;
    }

    public String getChatbotSessionId() {
        return chatbotSessionId;
    }

    public void setChatbotSessionId(String chatbotSessionId) {
        this.chatbotSessionId = chatbotSessionId;
    }

    public long getCreateTs() {
        return createTs;
    }

    public void setCreateTs(long createTs) {
        this.createTs = createTs;
    }

    public long getObsoleteTs() {
        return obsoleteTs;
    }

    public void setObsoleteTs(long obsoleteTs) {
        this.obsoleteTs = obsoleteTs;
    }

    public boolean isObsolete() {
        return obsolete;
    }

    public void setObsolete(boolean obsolete) {
        this.obsolete = obsolete;
    }

    public String getKnowledgeContentText() {
        return knowledgeContentText;
    }

    public void setKnowledgeContentText(String knowledgeContentText) {
        this.knowledgeContentText = knowledgeContentText;
    }

    public String getEmbeddingsIdList() {
        return embeddingsIdList;
    }

    public void setEmbeddingsIdList(String embeddingsIdList) {
        this.embeddingsIdList = embeddingsIdList;
    }
}
