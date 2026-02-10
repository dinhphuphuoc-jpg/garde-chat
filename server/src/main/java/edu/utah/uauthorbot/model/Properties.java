package edu.utah.uauthorbot.model;

import java.util.ArrayList;
import java.util.List;

public class Properties {
    private List<DataSlot> dataSlots;
    private SessionRegister initialSession;
    private String createSessionSecret;
    private boolean allowAnonymousSession;
    private int maxHoursDurationAnonymousSession;
    private Integer maxOpenAnonymousSessions;
    private int botTypingCharactersPerSecond;
    private int readDelayCharactersPerSecond;
    private SftpTarget sftpTarget;
    private LoggingConfig loggingConfig;


    public Properties() {
        this.setDataSlots(new ArrayList<>());
        this.allowAnonymousSession = false;
        this.maxOpenAnonymousSessions = 100;
        this.maxHoursDurationAnonymousSession = 1;
        this.botTypingCharactersPerSecond = 0;
        this.readDelayCharactersPerSecond = 0;
        this.createSessionSecret = "";
        // dataSlots: [],
        //        initialSession: initialSessionData,
        //        allowAnonymousSession: false,
        //        maxOpenAnonymousSessions: 0,
        //        maxHoursDurationAnonymousSession: 0,
        //        botTypingCharactersPerSecond: 0,
        //        readDelayCharactersPerSecond: 0,
        //        createSessionSecret: ''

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

    public Integer getReadDelayCharactersPerSecond() {
        return readDelayCharactersPerSecond;
    }

    public void setReadDelayCharactersPerSecond(Integer readDelayCharactersPerSecond) {
        this.readDelayCharactersPerSecond = readDelayCharactersPerSecond;
    }

    public SftpTarget getSftpTarget() {
        return sftpTarget;
    }

    public void setSftpTarget(SftpTarget sftpTarget) {
        this.sftpTarget = sftpTarget;
    }

    public LoggingConfig getLoggingConfig() {
        return loggingConfig;
    }

    public void setLoggingConfig(LoggingConfig loggingConfig) {
        this.loggingConfig = loggingConfig;
    }
}
