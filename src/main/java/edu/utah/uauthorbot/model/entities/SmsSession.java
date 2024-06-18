package edu.utah.uauthorbot.model.entities;


import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.*;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "sms_session")
public class SmsSession {
    @Id
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_session_id", unique = true)
    private ChatbotSession chatbotSession;

    @Column(name = "phone_number", length = 12)
    private String phoneNumber;

    @Column(name = "twilio_status", length = 12)
    private String twilioStatus;

    @Column(name = "user_optin_optout_status", length = 10)
    private String userOptinOptoutStatus;



    public SmsSession() {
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getTwilioStatus() {
        return twilioStatus;
    }

    public void setTwilioStatus(String twilioStatus) {
        this.twilioStatus = twilioStatus;
    }
}
