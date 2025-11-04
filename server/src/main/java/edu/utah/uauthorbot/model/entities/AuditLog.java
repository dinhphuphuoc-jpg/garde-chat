package edu.utah.uauthorbot.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "audit_log")
public class AuditLog {
    @Id
    private String id;

    @Column(length = 30)
    private String httpMethod;

    @Column
    private String endpoint;

    @Column
    private String username;

    @Column(length = 30)
    private String remoteAddress;

    @Column
    private long timestamp;

    public AuditLog() {
    }

    public AuditLog(String id, String httpMethod, String endpoint, String username, String remoteAddress, Instant timestampMillis) {
        this.id = id;
        this.httpMethod = httpMethod;
        this.endpoint = endpoint;
        this.username = username;
        this.remoteAddress = remoteAddress;
        this.timestamp = timestampMillis.toEpochMilli();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRemoteAddress() {
        return remoteAddress;
    }

    public void setRemoteAddress(String remoteAddress) {
        this.remoteAddress = remoteAddress;
    }

    public Instant getTimestamp() {
        return Instant.ofEpochMilli(timestamp);
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp.toEpochMilli();
    }
}


