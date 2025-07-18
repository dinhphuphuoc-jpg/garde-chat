package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.model.enums.CallStatus;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.util.Date;

@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
@Entity
@Table(name = "callback_queue")
public class Callback {
    @Id
    private String id; //UUID that identifies the callback attempt session id

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_session_id",
            foreignKey = @ForeignKey(name = "FK_cb_session", foreignKeyDefinition=""))
    ChatbotSession chatbotSession;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private CallStatus status;

    @Column(name = "create_ts", nullable = false)
    private Date createTs;

    @Column(name = "attempts", nullable = false, columnDefinition = "integer default 0")
    private int attempts;

    @Column(name = "delay_minutes", columnDefinition = "integer default 0")
    private Integer delay_minutes;

    @Column(name = "last_attempt_ts", nullable = true)
    private Date lastAttemptTs;

    @Column(name = "last_attempt_error_msg", nullable = true, columnDefinition="TEXT")
    private String lastAttemptErrorMsg;

    public Callback() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ChatbotSession getChatbotSession() {
        return chatbotSession;
    }

    public void setChatbotSession(ChatbotSession chatbotSession) {
        this.chatbotSession = chatbotSession;
    }

    public CallStatus getStatus() {
        return status;
    }

    public void setStatus(CallStatus status) {
        this.status = status;
    }

    public Date getCreateTs() {
        return createTs;
    }

    public void setCreateTs(Date createTs) {
        this.createTs = createTs;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public Date getLastAttemptTs() {
        return lastAttemptTs;
    }

    public void setLastAttemptTs(Date lastAttemptTs) {
        this.lastAttemptTs = lastAttemptTs;
    }

    public Integer getDelay_minutes() {
        if (this.delay_minutes == null)
            return 0;
        return delay_minutes;
    }

    public void setDelay_minutes(Integer delay_minutes) {
        this.delay_minutes = delay_minutes;
    }

    public String getLastAttemptErrorMsg() {
        return lastAttemptErrorMsg;
    }

    public void setLastAttemptErrorMsg(String lastAttemptErrorMsg) {
        this.lastAttemptErrorMsg = lastAttemptErrorMsg;
    }
}
