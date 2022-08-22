package edu.utah.uauthorbot.model;

import java.util.HashSet;
import java.util.Set;

public class Request {
    private String userName;
    private String userPwd;
    private Set<String> roles;

    public Request() {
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
}
