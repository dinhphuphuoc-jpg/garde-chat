package edu.utah.uauthorbot.model.entities;


import edu.utah.uauthorbot.config.ApplicationContextProvider;

import edu.utah.uauthorbot.services.Serialization;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "sms_message_log")
public class SmsMessageLog {
    @Id
    private String id;

    @ManyToOne(optional = true)
    @JoinColumn(name="sms_session_id", foreignKey = @ForeignKey(name = "FK_sms_session_message_log", foreignKeyDefinition=""))
    private SmsSession resolvedSmsSession;
    @Column
    private String direction;
    @Column
    private String deliveryStatus;
    @Column
    private Date createTs;
    @Column
    private Date deliveredTs;
    @Column
    private String twilioPhoneNumber;
    @Column
    private String userPhoneNumber;
    @Column(columnDefinition = "TEXT")
    private String message;
    @Column(name="twilio_object_json", columnDefinition="TEXT")
    private String twilioObject;
    @Column(name="twilio_status_object_json", columnDefinition="TEXT")
    private String twilioStatusObject;

    public SmsMessageLog() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public SmsSession getResolvedSmsSession() {
        return resolvedSmsSession;
    }

    public void setResolvedSmsSession(SmsSession resolvedSmsSession) {
        this.resolvedSmsSession = resolvedSmsSession;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public Date getCreateTs() {
        return createTs;
    }

    public void setCreateTs(Date createTs) {
        this.createTs = createTs;
    }

    public Date getDeliveredTs() {
        return deliveredTs;
    }

    public void setDeliveredTs(Date deliveredTs) {
        this.deliveredTs = deliveredTs;
    }

    public String getTwilioPhoneNumber() {
        return twilioPhoneNumber;
    }

    public void setTwilioPhoneNumber(String twilioPhoneNumber) {
        this.twilioPhoneNumber = twilioPhoneNumber;
    }

    public String getUserPhoneNumber() {
        return userPhoneNumber;
    }

    public void setUserPhoneNumber(String userPhoneNumber) {
        this.userPhoneNumber = userPhoneNumber;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getTwilioObject() {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        return serialization.deserializeFromJson(this.twilioObject, Object.class);
    }

    public void setTwilioObject(Object twilioObject) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        this.twilioObject = serialization.serializePojo(twilioObject);
    }

    public Object getTwilioStatusObject() {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        return serialization.deserializeFromJson(this.twilioStatusObject, Object.class);
    }

    public void setTwilioStatusObject(Object twilioStatusObject) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        this.twilioStatusObject = serialization.serializePojo(twilioStatusObject);
    }
}
