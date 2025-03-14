package edu.utah.uauthorbot.model.entities;

import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "chatbot_user")
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
public class User {

    @Id
    private String id;

    @Column
    private String userName;

    @Column
    private String firstName;

    @Column
    private String lastName;

    @Column
    private String email;

    @Column
    private String phone;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column
    private String userPass;

    @Column
    private boolean isEnabled;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private Set<UserRole> userRoles = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private Set<ChatbotCustodian> chatbotCustodianSet = new HashSet<>();

    @Column(name = "create_ts")
    private Long createTs;

    @Column(name = "update_ts")
    private Long updateTs;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getUserPass() {
        return userPass;
    }

    public void setUserPass(String userPass) {
        this.userPass = userPass;
    }

    public Set<UserRole> getUserRoles() {
        return userRoles;
    }

    public void setUserRoles(Set<UserRole> userRoles) {
        this.userRoles = userRoles;

        for (UserRole r : userRoles) {
            r.setUser(this);
        }
    }

    public Set<ChatbotCustodian> getChatbotCustodianSet() {
        return chatbotCustodianSet;
    }

    public void setChatbotCustodianSet(Set<ChatbotCustodian> chatbotCustodianSet) {
        this.chatbotCustodianSet = chatbotCustodianSet;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }

    public Instant getCreateTs() {
        if (createTs == null) {return null;}
        return Instant.ofEpochMilli(createTs);
    }

    public void setCreateTs(Instant createTs) {
        if (createTs == null) {this.createTs = null; return;}
        this.createTs = createTs.toEpochMilli();
    }

    public Instant getUpdateTs() {
        if (updateTs == null) {return null;}
        return Instant.ofEpochMilli(updateTs);
    }

    public void setUpdateTs(Instant updateTs) {
        if (updateTs == null) {this.updateTs = null; return;}
        this.updateTs = updateTs.toEpochMilli();
    }

}