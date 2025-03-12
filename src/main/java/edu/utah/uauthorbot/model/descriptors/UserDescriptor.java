package edu.utah.uauthorbot.model.descriptors;

import java.util.HashSet;
import java.util.Set;

public class UserDescriptor {
    private String id;
    private String userName;
    private String userPwd;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String comments;
    private Set<String> roles;
    private boolean isEnabled;
    private Set<String> chatbotCustodianSet;


    public UserDescriptor() {
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPwd() {
        return userPwd;
    }

    public void setUserPwd(String userPwd) {
        this.userPwd = userPwd;
    }

    public Set<String> getRoles() {
        if (roles == null)
            roles = new HashSet<>();
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Set<String> getChatbotCustodianSet() {
        return chatbotCustodianSet;
    }

    public void setChatbotCustodianSet(Set<String> chatbotCustodianSet) {
        this.chatbotCustodianSet = chatbotCustodianSet;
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
}
