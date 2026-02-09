package edu.utah.uauthorbot.model.entities;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.Instant;

@Entity
@Table(name = "access_token", uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id"})})
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
public class AccessToken {
    @Id
    private String id;

    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "FK_user_access_token", foreignKeyDefinition=""))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @Column(name = "token")
    private String token;

    @Column(name = "expires_at_ts")
    private Long expiresAtTs;

    public AccessToken() {
    }

    public AccessToken(String id, User user, String token, Instant expiresAtTs) {
        this.id = id;
        this.user = user;
        this.token = token;
        this.setExpiresAtTs(expiresAtTs);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Instant getExpiresAtTs() {
        return Instant.ofEpochMilli(this.expiresAtTs);
    }

    public void setExpiresAtTs(Instant expiresAtTs) {
        if (expiresAtTs == null) {this.expiresAtTs = null; return;}
        this.expiresAtTs = expiresAtTs.toEpochMilli();
    }
}
