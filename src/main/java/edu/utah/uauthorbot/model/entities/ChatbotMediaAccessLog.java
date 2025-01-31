package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.config.ApplicationContextProvider;
import edu.utah.uauthorbot.services.Serialization;
import edu.utah.uauthorbot.services.SerializationImpl;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.util.Date;
import java.util.Map;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "chatbot_media_access_log")
public class ChatbotMediaAccessLog {
    @Id
    private String id; //UUID that identifies the media access log

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_media_id",
            foreignKey = @ForeignKey(name = "FK_access_media", foreignKeyDefinition=""))
    ChatbotMedia chatbotMedia;

    @Column(name = "access_ts")
    private Date accessTs;

    @Column(name= "media_access_params" ,columnDefinition="TEXT")
    private String mediaAccessParameters;

    public ChatbotMediaAccessLog() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Date getAccessTs() {
        return accessTs;
    }

    public void setAccessTs(Date accessTs) {
        this.accessTs = accessTs;
    }

    public ChatbotMedia getChatbotMedia() {
        return chatbotMedia;
    }

    public void setChatbotMedia(ChatbotMedia chatbotMedia) {
        this.chatbotMedia = chatbotMedia;
    }

    public Map<String,String> getMediaAccessParameters() {
        if (this.mediaAccessParameters == null || this.mediaAccessParameters.isBlank() )
            return null;
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(SerializationImpl.class);
        return serialization.deserializeFromJson(this.mediaAccessParameters, Map.class);
    }

    public void setMediaAccessParameters(Map<String, String> mediaAccessParameters) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(SerializationImpl.class);
        this.mediaAccessParameters = serialization.serializePojo(mediaAccessParameters);
    }
}