package edu.utah.uauthorbot.model.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.utah.uauthorbot.model.descriptors.ChatbotLargeLanguageModelDescriptor;
import edu.utah.uauthorbot.model.enums.LlmType;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatGptCompletionLegacy;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.*;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "chatbot_llm", uniqueConstraints = {@UniqueConstraint(columnNames = {"name", "chatbot_id"})})
public class LargeLanguageModel {
    @Id
    private String id; //UUID that identifies the Large language model id

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id",
            foreignKey = @ForeignKey(name = "FK_llm_chatbot", foreignKeyDefinition=""))
    Chatbot chatbot;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private LlmType llmType;

    @Column(name = "local_knowledge_mame")
    private String localKnowledgeName;

    @Column(name = "restrict_local_knowledge")
    private Boolean restrictToLocalKnowledge;

    @JsonIgnore
    @Column(columnDefinition="TEXT")
    private String chatGptCompletionJson;

    @JsonIgnore
    @Column(columnDefinition="TEXT")
    private String chatGptCompletionLegacyJson;

    @Transient
    private ChatCompletionRequest chatCompletionRequest;

    @Transient
    private ChatGptCompletionLegacy chatGptCompletionLegacy;


    public LargeLanguageModel() {
    }

    public LargeLanguageModel(ChatbotLargeLanguageModelDescriptor descriptor) {
        this.id = descriptor.getId();
        this.name = descriptor.getName();
        this.llmType = descriptor.getLlmType();
        this.chatCompletionRequest = descriptor.getChatGptCompletion();
        this.chatGptCompletionLegacy = descriptor.getChatGptCompletionLegacy();
        this.localKnowledgeName = descriptor.getLocalKnowledgeName();
        this.restrictToLocalKnowledge = descriptor.isRestrictToLocalKnowledgeOnly();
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

    public void setName(String name) {
        this.name = name;
    }

    public LlmType getLlmType() {
        return llmType;
    }

    public void setLlmType(LlmType llmType) {
        this.llmType = llmType;
    }

    public String getLocalKnowledgeName() {
        return localKnowledgeName;
    }

    public void setLocalKnowledgeName(String localKnowledgeName) {
        this.localKnowledgeName = localKnowledgeName;
    }

    public Boolean isRestrictToLocalKnowledge() {
        return restrictToLocalKnowledge;
    }

    public void setRestrictToLocalKnowledge(Boolean restrictToLocalKnowledge) {
        this.restrictToLocalKnowledge = restrictToLocalKnowledge;
    }

    public String getChatGptCompletionJson() {
        return chatGptCompletionJson;
    }

    public void setChatGptCompletionJson(String chatGptCompletionJson) {
        this.chatGptCompletionJson = chatGptCompletionJson;
    }

    public String getChatGptCompletionLegacyJson() {
        return chatGptCompletionLegacyJson;
    }

    public void setChatGptCompletionLegacyJson(String chatGptCompletionLegacyJson) {
        this.chatGptCompletionLegacyJson = chatGptCompletionLegacyJson;
    }

    public ChatCompletionRequest getChatGptCompletion() {
        return chatCompletionRequest;
    }

    public void setChatGptCompletion(ChatCompletionRequest chatCompletionRequest) {
        this.chatCompletionRequest = chatCompletionRequest;
    }

    public ChatGptCompletionLegacy getChatGptCompletionLegacy() {
        return chatGptCompletionLegacy;
    }

    public void setChatGptCompletionLegacy(ChatGptCompletionLegacy chatGptCompletionLegacy) {
        this.chatGptCompletionLegacy = chatGptCompletionLegacy;
    }
}
