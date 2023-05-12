package edu.utah.uauthorbot.model.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.descriptors.ChatbotMediaDescriptor;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.model.enums.MediaType;
import org.hibernate.annotations.TypeDef;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.*;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "chatbot_media", uniqueConstraints = {@UniqueConstraint(columnNames = {"label", "chatbot_id"})})
public class ChatbotMedia {
    @Id
    private String id; //UUID that identifies the media id

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id",
            foreignKey = @ForeignKey(name = "FK_media_chatbot", foreignKeyDefinition=""))
    Chatbot chatbot;

    @Column(name = "label", nullable = false)
    private String label;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private MediaType mediaType;

    @JsonIgnore
    @Column(columnDefinition="TEXT")
    private String mediaContentJson;

    @Transient
    private MediaContent mediaContent;

    public ChatbotMedia() {
    }

    public ChatbotMedia(ChatbotMediaDescriptor chatbotMediaDescriptor) {
        this.id = chatbotMediaDescriptor.getId();
        this.label = chatbotMediaDescriptor.getLabel();
        this.mediaContent = chatbotMediaDescriptor.getMediaContent();
        this.mediaType = chatbotMediaDescriptor.getMediaType();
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

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public MediaType getMediaType() {
        return mediaType;
    }

    public void setMediaType(MediaType mediaType) {
        this.mediaType = mediaType;
    }

    public String getMediaContentJson() {
        return mediaContentJson;
    }

    public void setMediaContentJson(String mediaContentJson) {
        this.mediaContentJson = mediaContentJson;
    }

    public MediaContent getMediaContent() {
        return mediaContent;
    }

    public void setMediaContent(MediaContent mediaContent) {
        this.mediaContent = mediaContent;
    }
}
