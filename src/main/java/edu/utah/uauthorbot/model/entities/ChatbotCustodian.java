package edu.utah.uauthorbot.model.entities;

import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import jakarta.persistence.*;
import java.util.Date;

@Table(name = "chatbot_custodian")
@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
public class ChatbotCustodian {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @JoinColumn(name = "chatbot_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Chatbot chatbot;

    @JoinColumn(name = "user_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @Column
    private Date editCheckoutTs;

    public int getId() {
        return id;
    }

    public void setId(int id) {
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