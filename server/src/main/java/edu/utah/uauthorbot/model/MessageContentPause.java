package edu.utah.uauthorbot.model;

public class MessageContentPause implements IMessageContent{
    private String pauseText;
    public MessageContentPause() {

    }

    public String getPauseText() {
        return pauseText;
    }

    public void setPauseText(String pauseText) {
        this.pauseText = pauseText;
    }
}
