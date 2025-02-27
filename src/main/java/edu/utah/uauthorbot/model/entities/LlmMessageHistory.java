package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.config.ApplicationContextProvider;
import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.services.Serialization;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "llm_message_history")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
public class LlmMessageHistory {
    @Id
    private String id;

    @Column(nullable = false)
    private String sessionId;

    @Column(columnDefinition="TEXT")
    private String messages;

    @Column(name = "create_ts", nullable = false)
    private Date createTs;

    @Column(name = "lastupdate_ts", nullable = false)
    private Date lastUpdateTs;

    public LlmMessageHistory() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getMessages() {
        return messages;
    }

    public void setMessages(String messages) {
        this.messages = messages;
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
}
