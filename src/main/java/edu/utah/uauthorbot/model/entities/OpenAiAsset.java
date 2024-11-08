package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.model.enums.OpenAiAssetType;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import jakarta.persistence.*;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "openai_asset")
public class OpenAiAsset {
    @Id
    private String openaiId;
    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id", foreignKey = @ForeignKey(name = "FK_openai_asset_chatbot", foreignKeyDefinition=""))
    private Chatbot chatbot;
    @Column
    @Enumerated(EnumType.STRING)
    private OpenAiAssetType openAiAssetType;

    public OpenAiAsset() {
    }

    public String getOpenaiId() {
        return openaiId;
    }

    public void setOpenaiId(String openaiId) {
        this.openaiId = openaiId;
    }

    public Chatbot getChatbot() {
        return chatbot;
    }

    public void setChatbot(Chatbot chatbot) {
        this.chatbot = chatbot;
    }

    public OpenAiAssetType getOpenAiAssetType() {
        return openAiAssetType;
    }

    public void setOpenAiAssetType(OpenAiAssetType openAiAssetType) {
        this.openAiAssetType = openAiAssetType;
    }
}
