package edu.utah.uauthorbot.model;

import java.util.List;

public class Properties {
    private List<DataSlot> dataSlots;
    private SessionRegister initialSession;
    private boolean allowAnonymousSession;
    private int maxHoursDurationAnonymousSession;
    private int maxOpenAnonymousSessions;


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

}
