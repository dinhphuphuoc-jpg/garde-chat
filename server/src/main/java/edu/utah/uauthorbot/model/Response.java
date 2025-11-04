package edu.utah.uauthorbot.model;

import java.util.ArrayList;
import java.util.List;

public class Response {
    private String token;
    private List<String> roles;

    public Response() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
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
