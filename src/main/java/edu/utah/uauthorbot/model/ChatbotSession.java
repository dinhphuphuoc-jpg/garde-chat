package edu.utah.uauthorbot.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;

import javax.persistence.*;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "chatbot_session")
public class ChatbotSession {
    @Id
    private String id; //UUID that identifies the session id

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id",
            foreignKey = @ForeignKey(name = "FK_session_chatbot", foreignKeyDefinition=""))
    Chatbot chatbot;

    @Column(name = "status", nullable = false)
    private ChatbotSessionStatus status;
    @Column(name = "create_ts", nullable = false)
    private Date createTs;
    @Column(name = "start_ts", nullable = true)
    private Date startTs;
    @Column(name = "last_iteraction_ts", nullable = true)
    private Date lastInteractionTs;
    @Column(name = "finish_ts", nullable = true)
    private Date finishTs;

    @JsonIgnore
    @Lob
    @Column(name = "data_slots_json", nullable = true)
    private String dataSlotsJson;
    @JsonIgnore
    @Lob
    @Column(name = "transcript_json", nullable = true)
    private String transcriptJson;

    @Transient
    private Map<String, Object> dataSlots;



    public ChatbotSession() {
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

    public ChatbotSessionStatus getStatus() {
        return status;
    }

    public void setStatus(ChatbotSessionStatus status) {
        this.status = status;
    }

    public Date getCreateTs() {
        return createTs;
    }

    public void setCreateTs(Date createTs) {
        this.createTs = createTs;
    }

    public Date getStartTs() {
        return startTs;
    }

    public void setStartTs(Date startTs) {
        this.startTs = startTs;
    }

    public Date getLastInteractionTs() {
        return lastInteractionTs;
    }

    public void setLastInteractionTs(Date lastInteractionTs) {
        this.lastInteractionTs = lastInteractionTs;
    }

    public Date getFinishTs() {
        return finishTs;
    }

    public void setFinishTs(Date finishTs) {
        this.finishTs = finishTs;
    }

    public String getDataSlotsJson() {
        return dataSlotsJson;
    }

    public void setDataSlotsJson(String dataSlotsJson) {
        this.dataSlotsJson = dataSlotsJson;
    }

    public String getTranscriptJson() {
        return transcriptJson;
    }

    public void setTranscriptJson(String transcriptJson) {
        this.transcriptJson = transcriptJson;
    }

    public Map<String, Object> getDataSlots() {
        return dataSlots;
    }

    public void setDataSlots(Map<String, Object> dataSlots) {
        this.dataSlots = dataSlots;
    }
}
