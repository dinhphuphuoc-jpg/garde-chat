package edu.utah.uauthorbot.model.entities;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.Instant;
import java.util.Date;

@Entity
@Table(name = "chatbot_edit_lock", uniqueConstraints = {@UniqueConstraint(columnNames = {"chatbot_id"})})
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
public class ChatbotEditLock {
    @Id
    private String id;

    @JoinColumn(name = "chatbot_id", nullable = false, foreignKey = @ForeignKey(name = "FK_chatbot_edit_lock", foreignKeyDefinition=""))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Chatbot chatbot;

    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "FK_user_edit_lock", foreignKeyDefinition=""))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @Column(name = "locked_ts")
    private Long lockedTs;

    public ChatbotEditLock() {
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Instant getLockedTs() {
        return Instant.ofEpochMilli(this.lockedTs);
    }

    public void setLockedTs(Instant lockedTs) {
        if (lockedTs == null) {this.lockedTs = null; return;}
        this.lockedTs = lockedTs.toEpochMilli();
    }
}
