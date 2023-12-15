package edu.utah.uauthorbot.model.entities;


import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.*;
import java.util.List;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "openai_assistant", uniqueConstraints = {@UniqueConstraint(columnNames = {"openai_id"})})
public class OpenAiAssistant {
    @Id
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id", foreignKey = @ForeignKey(name = "FK_assistant_chatbot", foreignKeyDefinition=""))
    Chatbot chatbot;


    @Column
    private String openaiId;

    @Column
    private String openaiObject;//this should be always set to assistant

    @Column
    private Long openaiCreatedAt;

    @Column
    private String openaiName;

    @Column
    private String openaiDescription;

    @Column(columnDefinition="TEXT", length = 32768)
    private String openaiInstructions;

    @Column(columnDefinition="TEXT")
    private String openaiToolsJson;


    @Column
    @ElementCollection
    private List<String> openaiFileIds;


    @Column(columnDefinition = "TEXT")
    private String openaiMetadataJson;

    public OpenAiAssistant() {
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

    public String getOpenaiToolsJson() {
        return openaiToolsJson;
    }

    public void setOpenaiToolsJson(String openaiToolsJson) {
        this.openaiToolsJson = openaiToolsJson;
    }

    public List<String> getOpenaiFileIds() {
        return openaiFileIds;
    }

    public void setOpenaiFileIds(List<String> openaiFileIds) {
        this.openaiFileIds = openaiFileIds;
    }

    public String getOpenaiMetadataJson() {
        return openaiMetadataJson;
    }

    public void setOpenaiMetadataJson(String openaiMetadataJson) {
        this.openaiMetadataJson = openaiMetadataJson;
    }
}
