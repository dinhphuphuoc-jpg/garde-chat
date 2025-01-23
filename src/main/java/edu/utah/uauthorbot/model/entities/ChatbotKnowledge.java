
package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.model.descriptors.ChatbotKnowledgeDescriptor;
import edu.utah.uauthorbot.model.enums.OpenaiFilePurpose;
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

    @Column
    private Boolean localOnly;

    @Column
    private String openaiFileId;

    @Column
    private String openaiFileName;

    @Column
    @Enumerated(EnumType.STRING)
    private OpenaiFilePurpose openaiPurpose; //this should be assistants or assistants_output.

    @Column
    private Long openaiCreatedAt;

    @Column
    private Long openaiBytes;

    @Column
    private Boolean synchronizedWithOpenai;

    public ChatbotKnowledge() {
    }

    public ChatbotKnowledge(ChatbotKnowledgeDescriptor descriptor) {
        this.id = descriptor.getId();
        this.name = descriptor.getName();
        this.knowledgeText = descriptor.getKnowledgeText();
        this.setReferenceId(descriptor.getReferenceId());
        this.setLocalOnly(descriptor.getLocalOnly());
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

    public Boolean getLocalOnly() {
        return localOnly;
    }

    public void setLocalOnly(Boolean localOnly) {
        this.localOnly = localOnly;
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
}
