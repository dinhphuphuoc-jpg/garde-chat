package edu.utah.uauthorbot.model.entities;


import edu.utah.uauthorbot.config.ApplicationContextProvider;
import edu.utah.uauthorbot.model.AiAssistantParameters;
import edu.utah.uauthorbot.services.Serialization;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
@Table(name = "ai_assistant", uniqueConstraints = {@UniqueConstraint(columnNames = {"chatbot_id", "name"}) })
public class AiAssistant {
    @Id
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id", foreignKey = @ForeignKey(name = "FK_assistant_chatbot", foreignKeyDefinition=""))
    Chatbot chatbot;

    @Column(name="name")
    private String name;

    @Column(name="llm_model")
    private String llmModelConfigName;

    @Column(columnDefinition = "TEXT", name="parameters_json")
    private String parameters;

    @Column
    private String description;

    @Column(columnDefinition="TEXT", length = 32768)
    private String instructions;

    /**
     * This represents the list of knowledge IDs that are available for the assistant.
     */
    @Column(columnDefinition="TEXT")
    private String knowledgeReferenceIds;

    // Default to true in Java and enforce DB default
    @Column(name = "is_enabled", nullable = false, columnDefinition = "boolean default true")
    private boolean isEnabled;

    public AiAssistant() {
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

    public String getName() {
        return name;
    }

    public void setName(String openaiName) {
        this.name = openaiName;
    }

    public String getLlmModelConfigName() {
        return llmModelConfigName;
    }

    public void setLlmModelConfigName(String openaiModel) {
        this.llmModelConfigName = openaiModel;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String openaiDescription) {
        this.description = openaiDescription;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String openaiInstructions) {
        this.instructions = openaiInstructions;
    }

    public List<String> getKnowledgeReferenceIds() {
        if (this.knowledgeReferenceIds == null || this.knowledgeReferenceIds.isEmpty() || this.knowledgeReferenceIds.isBlank())
            return new ArrayList<>();
        return Arrays.asList(this.knowledgeReferenceIds.split(","));
    }

    public void setKnowledgeReferenceIds(List<String> knowledgeIds) {
        if (knowledgeIds == null || knowledgeIds.isEmpty()) {
            this.knowledgeReferenceIds = null;
            return;
        }
        this.knowledgeReferenceIds = String.join(",", knowledgeIds);
    }

    public void setKnowledgeReferenceIds(String knowledgeReferenceIds) {
        this.knowledgeReferenceIds = knowledgeReferenceIds;
    }

    public AiAssistantParameters getParameters() {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        return serialization.deserializeFromJson(this.parameters, AiAssistantParameters.class);
    }

    public void setParameters(AiAssistantParameters parameters) {
         Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
         this.parameters = serialization.serializePojo(parameters);
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }
}
