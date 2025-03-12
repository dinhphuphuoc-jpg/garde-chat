package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.model.enums.Role;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import jakarta.persistence.*;

@Table(name = "user_role")
@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
public class UserRole {

    @Id
    private String id;

    @Column
    @Enumerated(EnumType.STRING)
    private Role role;

    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "FK_chatbot_user_user_role", foreignKeyDefinition=""))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

}