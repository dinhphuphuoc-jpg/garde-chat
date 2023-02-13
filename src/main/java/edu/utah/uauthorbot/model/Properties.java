package edu.utah.uauthorbot.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Properties {
    private List<DataSlot> dataSlots;
    private SessionRegister initialSession;
    private String createSessionSecret;
    private boolean allowAnonymousSession;
    private int maxHoursDurationAnonymousSession;
    private int maxOpenAnonymousSessions;
    private int botTypingCharactersPerSecond;
    private SftpTarget sftpTarget;


    public Properties() {
    }

    public List<DataSlot> getDataSlots() {
        return dataSlots;
    }

    public void setDataSlots(List<DataSlot> dataSlots) {
        this.dataSlots = dataSlots;
    }

    public SessionRegister getInitialSession() {
        return initialSession;
    }

    public void setInitialSession(SessionRegister initialSession) {
        this.initialSession = initialSession;
    }

    public String getCreateSessionSecret() {
        return createSessionSecret;
    }

    public void setCreateSessionSecret(String createSessionSecret) {
        this.createSessionSecret = createSessionSecret;
    }

    public boolean isAllowAnonymousSession() {
        return allowAnonymousSession;
    }

    public void setAllowAnonymousSession(boolean allowAnonymousSession) {
        this.allowAnonymousSession = allowAnonymousSession;
    }

    public int getMaxHoursDurationAnonymousSession() {
        return maxHoursDurationAnonymousSession;
    }

    public void setMaxHoursDurationAnonymousSession(int maxHoursDurationAnonymousSession) {
        this.maxHoursDurationAnonymousSession = maxHoursDurationAnonymousSession;
    }

    public int getMaxOpenAnonymousSessions() {
        return maxOpenAnonymousSessions;
    }

    public void setMaxOpenAnonymousSessions(int maxOpenAnonymousSessions) {
        this.maxOpenAnonymousSessions = maxOpenAnonymousSessions;
    }

    public int getBotTypingCharactersPerSecond() {
        return botTypingCharactersPerSecond;
    }

    public void setBotTypingCharactersPerSecond(int botTypingCharactersPerSecond) {
        this.botTypingCharactersPerSecond = botTypingCharactersPerSecond;
    }

    public SftpTarget getSftpTarget() {
        return sftpTarget;
    }

    public void setSftpTarget(SftpTarget sftpTarget) {
        this.sftpTarget = sftpTarget;
    }
}
