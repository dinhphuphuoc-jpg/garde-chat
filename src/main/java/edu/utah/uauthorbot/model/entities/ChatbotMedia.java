package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.config.ApplicationContextProvider;
import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.descriptors.ChatbotMediaDescriptor;
import edu.utah.uauthorbot.model.enums.MediaType;
import edu.utah.uauthorbot.services.Serialization;
import edu.utah.uauthorbot.services.SerializationImpl;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import jakarta.persistence.*;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "chatbot_media", uniqueConstraints = {@UniqueConstraint(columnNames = {"name", "chatbot_id"})})
public class ChatbotMedia {
    @Id
    private String id; //UUID that identifies the media id

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id",
            foreignKey = @ForeignKey(name = "FK_media_chatbot", foreignKeyDefinition=""))
    Chatbot chatbot;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private MediaType mediaType;

    @Column(name= "media_content_json" ,columnDefinition="TEXT")
    private String mediaContent;

    public ChatbotMedia() {
    }

    public ChatbotMedia(ChatbotMediaDescriptor chatbotMediaDescriptor) {
        this.id = chatbotMediaDescriptor.getId();
        this.name = chatbotMediaDescriptor.getName();
        this.setMediaContent(chatbotMediaDescriptor.getMediaContent());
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MediaType getMediaType() {
        return mediaType;
    }

    public void setMediaType(MediaType mediaType) {
        this.mediaType = mediaType;
    }

    public MediaContent getMediaContent() {
        if (this.mediaContent == null || this.mediaContent.isBlank() )
            return null;
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(SerializationImpl.class);
        return serialization.deserializeFromJson(this.mediaContent, MediaContent.class);
    }

    public void setMediaContent(MediaContent mediaContent) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(SerializationImpl.class);
        this.mediaContent = serialization.serializePojo(mediaContent);
    }
}
