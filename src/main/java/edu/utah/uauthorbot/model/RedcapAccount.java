package edu.utah.uauthorbot.model;

import edu.utah.uauthorbot.model.enums.RedcapSessionCardinalityType;

public class RedcapAccount {
    private String serverUrl;
    private String apiToken;
    private RedcapSessionCardinalityType sessionCardinalityType;

    public RedcapAccount() {
    }

    public RedcapAccount(String serverUrl, String apiToken, RedcapSessionCardinalityType sessionCardinalityType) {
        this.serverUrl = serverUrl;
        this.apiToken = apiToken;
        this.sessionCardinalityType = sessionCardinalityType;
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public String getApiToken() {
        return apiToken;
    }

    public void setApiToken(String apiToken) {
        this.apiToken = apiToken;
    }

    public RedcapSessionCardinalityType getSessionCardinalityType() {
        return sessionCardinalityType;
    }

    public void setSessionCardinalityType(RedcapSessionCardinalityType sessionCardinalityType) {
        this.sessionCardinalityType = sessionCardinalityType;
    }
}
