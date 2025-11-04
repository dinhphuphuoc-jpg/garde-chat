package edu.utah.uauthorbot.model.entities;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.util.Date;

@Table(name = "chatbot_custodian")
@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
public class ChatbotCustodian {
    @Id
    private String id;

    @JoinColumn(name = "chatbot_id", nullable = false, foreignKey = @ForeignKey(name = "FK_chatbot_custodian", foreignKeyDefinition=""))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Chatbot chatbot;

    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "FK_user_custodian", foreignKeyDefinition=""))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @Column
    private Date editCheckoutTs;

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

    public Date getEditCheckoutTs() {
        return editCheckoutTs;
    }

    public void setEditCheckoutTs(Date editCheckoutTs) {
        this.editCheckoutTs = editCheckoutTs;
    }
}