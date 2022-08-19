package edu.utah.uauthorbot.model;

import java.util.ArrayList;
import java.util.List;

public class Request {
    private String userName;
    private String userPwd;
    private List<String> roles;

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

    public List<String> getRoles() {
        if (roles == null)
            roles = new ArrayList<>();
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
