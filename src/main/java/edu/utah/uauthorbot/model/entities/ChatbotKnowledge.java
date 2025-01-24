
package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.model.descriptors.ChatbotKnowledgeDescriptor;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import jakarta.persistence.*;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "chatbot_knowledge", uniqueConstraints = {@UniqueConstraint(columnNames = {"name", "chatbot_id"})})
public class ChatbotKnowledge {
    @Id
    private String id; //UUID that identifies the Large language model id

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id",
            foreignKey = @ForeignKey(name = "FK_llm_chatbot", foreignKeyDefinition=""))
    Chatbot chatbot;

    @Column
    private String referenceId;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition="TEXT")
    private String knowledgeText;

    @Column(columnDefinition="TEXT")
    private String embeddingsIdList;

    public ChatbotKnowledge() {
    }

    public ChatbotKnowledge(ChatbotKnowledgeDescriptor descriptor) {
        this.id = descriptor.getId();
        this.name = descriptor.getName();
        this.knowledgeText = descriptor.getKnowledgeText();
        this.setReferenceId(descriptor.getReferenceId());
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Chatbot getChatbot() {
        return chatbot;
    }

    public void setChatbot(Chatbot chatbot) {
        this.chatbot = chatbot;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getEmbeddingsIdList() {
        return embeddingsIdList;
    }

    public void setEmbeddingsIdList(String embeddingsIdList) {
        this.embeddingsIdList = embeddingsIdList;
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
