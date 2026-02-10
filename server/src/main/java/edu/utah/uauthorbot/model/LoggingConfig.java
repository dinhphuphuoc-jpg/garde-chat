package edu.utah.uauthorbot.model;

public class LoggingConfig {
    /**
     * Indicates whether the system should log the IP Address of the user when a chatbot session is launched
     */
    private boolean sessionLaunchIpAddress;

    public LoggingConfig() {
    }

    public boolean isSessionLaunchIpAddress() {
        return sessionLaunchIpAddress;
    }

    public void setSessionLaunchIpAddress(boolean sessionLaunchIpAddress) {
        this.sessionLaunchIpAddress = sessionLaunchIpAddress;
    }
}
