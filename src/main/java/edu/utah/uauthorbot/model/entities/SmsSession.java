package edu.utah.uauthorbot.model.entities;


import edu.utah.uauthorbot.config.ApplicationContextProvider;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.enums.SmsSessionStatus;
import edu.utah.uauthorbot.services.Serialization;
import edu.utah.uauthorbot.services.SerializationImpl;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import jakarta.persistence.*;
import java.util.Date;
import java.util.Map;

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

    @Column(name = "opt_out")
    private boolean optOut;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private SmsSessionStatus status;

    @Column(name = "status_msg")
    private String statusMsg;

    @Column
    private Date createTs;

    @Column
    private Date lastUpdateTs;

    @Column(name = "twilio_validation_object_json", columnDefinition = "TEXT")
    private String twilioValidationObject;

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

    public boolean isOptOut() {
        return optOut;
    }

    public void setOptOut(boolean optOut) {
        this.optOut = optOut;
    }

    public SmsSessionStatus getStatus() {
        return status;
    }

    public void setStatus(SmsSessionStatus status) {
        this.status = status;
    }

    public String getStatusMsg() {
        return statusMsg;
    }

    public void setStatusMsg(String statusMsg) {
        this.statusMsg = statusMsg;
    }

    public Date getCreateTs() {
        return createTs;
    }

    public void setCreateTs(Date createTs) {
        this.createTs = createTs;
    }

    public Date getLastUpdateTs() {
        return lastUpdateTs;
    }

    public void setLastUpdateTs(Date lastUpdateTs) {
        this.lastUpdateTs = lastUpdateTs;
    }

    public Object getTwilioValidationObject() {
        if (this.twilioValidationObject == null )
            return null;
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(SerializationImpl.class);
        return serialization.deserializeFromJson(this.twilioValidationObject, Object.class);
    }

    public void setTwilioValidationObject(Object twilioValidationObject) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(SerializationImpl.class);
        this.twilioValidationObject = serialization.serializePojo(twilioValidationObject);
    }
}
