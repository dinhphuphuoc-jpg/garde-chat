package edu.utah.uauthorbot.model.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.*;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Entity
//@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "chatbot_trained_model")
public class ChatbotTrainedModel {
    @Id
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id",
            foreignKey = @ForeignKey(name = "FK_trained_model_chatbot", foreignKeyDefinition=""))
    Chatbot chatbot;

    @Column (name = "is_current", nullable = false)
    private boolean isCurrent;


    @Column(name = "trained_ts", nullable = false)
    private Date trainedTs;

    @Column(name = "loaded_by_rasa_ts")
    private Date loadedByRasaTs;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "trained_content_hash", nullable = false, unique = true)
    private String trainedContentHash;

    @Lob
    @Column(name = "trained_content_model", nullable = false)
    @Basic(fetch = FetchType.LAZY)
    private byte[] trainedContentModel;

    @JsonIgnore
//    @Lob
    @Column(columnDefinition="TEXT")
    private String propertiesJson;

    @Column(columnDefinition="TEXT", nullable = false)
    private String content;

    public ChatbotTrainedModel() {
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

    public boolean isCurrent() {
        return isCurrent;
    }

    public void setCurrent(boolean current) {
        isCurrent = current;
    }

    public Date getTrainedTs() {
        return trainedTs;
    }

    public void setTrainedTs(Date trainedTs) {
        this.trainedTs = trainedTs;
    }

    public Date getLoadedByRasaTs() {
        return loadedByRasaTs;
    }

    public void setLoadedByRasaTs(Date loadedByRasaTs) {
        this.loadedByRasaTs = loadedByRasaTs;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getTrainedContentHash() {
        return trainedContentHash;
    }

    public void setTrainedContentHash(String trainedContentHash) {
        this.trainedContentHash = trainedContentHash;
    }

    public byte[] getTrainedContentModel() {
        return trainedContentModel;
    }

    public void setTrainedContentModel(byte[] trainedContentModel) {
        this.trainedContentModel = trainedContentModel;
    }

    public String getPropertiesJson() {
        return propertiesJson;
    }

    public void setPropertiesJson(String propertiesJson) {
        this.propertiesJson = propertiesJson;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
