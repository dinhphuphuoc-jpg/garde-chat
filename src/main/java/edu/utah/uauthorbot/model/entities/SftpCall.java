package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.model.enums.CallStatus;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import jakarta.persistence.*;
import java.util.Date;

@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
@Entity
@Table(name = "sftp_queue")
public class SftpCall {
    @Id
    private String id; //UUID that identifies the callback attempt session id

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_session_id", unique = true,
            foreignKey = @ForeignKey(name = "FK_sftp_cb_session", foreignKeyDefinition=""))
    ChatbotSession chatbotSession;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private CallStatus status;

    @Column(name = "create_ts", nullable = false)
    private Date createTs;

    @Column(name = "attempts", nullable = false, columnDefinition = "integer default 0")
    private int attempts;

    @Column(name = "last_attempt_ts", nullable = true)
    private Date lastAttemptTs;

    @Column(name = "last_attempt_error_msg", nullable = true, columnDefinition="TEXT")
    private String lastAttemptErrorMsg;

    public SftpCall() {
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

    public String getLastAttemptErrorMsg() {
        return lastAttemptErrorMsg;
    }

    public void setLastAttemptErrorMsg(String lastAttemptErrorMsg) {
        this.lastAttemptErrorMsg = lastAttemptErrorMsg;
    }
}
