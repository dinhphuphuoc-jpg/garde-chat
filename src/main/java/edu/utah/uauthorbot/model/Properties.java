package edu.utah.uauthorbot.model;

import java.util.List;

public class Properties {
    private List<DataSlot> dataSlots;
    private SessionRegister initialDemoSession;

    public Properties() {
    }

    public List<DataSlot> getDataSlots() {
        return dataSlots;
    }

    public void setDataSlots(List<DataSlot> dataSlots) {
        this.dataSlots = dataSlots;
    }

    public SessionRegister getInitialDemoSession() {
        return initialDemoSession;
    }

    public void setInitialDemoSession(SessionRegister initialDemoSession) {
        this.initialDemoSession = initialDemoSession;
    }
}
