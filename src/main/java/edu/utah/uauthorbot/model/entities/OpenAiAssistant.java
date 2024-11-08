package edu.utah.uauthorbot.model.entities;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "openai_assistant", uniqueConstraints = {@UniqueConstraint(columnNames = {"openai_id"}), @UniqueConstraint(columnNames = {"chatbot_id", "openai_name"}) })
public class OpenAiAssistant {
    @Id
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id", foreignKey = @ForeignKey(name = "FK_assistant_chatbot", foreignKeyDefinition=""))
    Chatbot chatbot;

    @Column(name="openai_id", unique = true)
    private String openaiId;

    @Column
    private String openaiObject;//this should be always set to assistant

    @Column
    private Long openaiCreatedAt;

    @Column(name="openai_name")
    private String openaiName;

    @Column
    private String openaiModel;

    @Column
    private String openaiDescription;

    @Column(columnDefinition="TEXT", length = 32768)
    private String openaiInstructions;

    @Column(columnDefinition="TEXT")
    private String openaiTools;

    @Column(columnDefinition="TEXT")
    private String openaiFileIds;

    @Column
    private String openaiVectorStoreId;


    /**
     * This represents the list of knowledge IDs that are available for the assistant.
     */
    @Column(columnDefinition="TEXT")
    private String knowledgeReferenceIds;


    @Column(columnDefinition = "TEXT")
    private String openaiMetadata;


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

    public String getOpenaiModel() {
        return openaiModel;
    }

    public void setOpenaiModel(String openaiModel) {
        this.openaiModel = openaiModel;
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

    public List<Map<String, String>> getOpenaiTools() {
        if (this.openaiTools == null || this.openaiTools.isBlank() )
            return null;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(this.openaiTools, new TypeReference<List<Map<String, String>>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing JSON", e);
        }
    }

    public void setOpenaiTools(List<Map<String, String>> openaiTools) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            this.openaiTools = objectMapper.writeValueAsString(openaiTools);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing JSON", e);
        }
    }

    public List<String> getOpenaiFileIds() {
        if (this.openaiFileIds == null || this.openaiFileIds.isEmpty() || this.openaiFileIds.isBlank())
            return null;
        return Arrays.asList(this.openaiFileIds.split(","));
    }

    public void setOpenaiFileIds(List<String> openaiFileIds) {
        if (openaiFileIds == null || openaiFileIds.isEmpty()) {
            this.openaiFileIds = null;
            return;
        }
        this.openaiFileIds = String.join(",", openaiFileIds);
    }


    public String getOpenaiVectorStoreId() {
        return openaiVectorStoreId;
    }

    public void setOpenaiVectorStoreId(String openaiVectorStoreId) {
        this.openaiVectorStoreId = openaiVectorStoreId;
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


    public Object getOpenaiMetadata() {
        if (this.openaiMetadata == null || this.openaiMetadata.isBlank() )
            return null;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(this.openaiMetadata, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing JSON", e);
        }
    }

    public void setOpenaiMetadata(Object openaiMetadata) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            this.openaiMetadata = objectMapper.writeValueAsString(openaiMetadata);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing JSON", e);
        }
    }
}
