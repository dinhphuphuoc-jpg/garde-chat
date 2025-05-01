package edu.utah.uauthorbot.model;

import java.util.List;

public class MessageButton {
    private String title;
    private String payload;
    private String profile;
    private List<DataSlotOptionPayload> dataSlotOptionPayloadList;

    public MessageButton() {
    }

    public MessageButton(String title, String payload) {
        this.title = title;
        this.payload = payload;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public List<DataSlotOptionPayload> getDataSlotOptionPayloadList() {
        if (dataSlotOptionPayloadList == null)
            dataSlotOptionPayloadList = new java.util.LinkedList<>();
        return dataSlotOptionPayloadList;
    }

    public void setDataSlotOptionPayloadList(List<DataSlotOptionPayload> dataSlotOptionPayloadList) {
        this.dataSlotOptionPayloadList = dataSlotOptionPayloadList;
    }
}
