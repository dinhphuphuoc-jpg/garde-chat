package edu.utah.uauthorbot.rasamodel;

public class ResponseButton implements IRasaBaseModel{
    private String title;
    private String payload;

    public ResponseButton() {
    }

    @Override
    public String toYaml() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("    - title: " + title);
        sb.append("\n");
        sb.append("      payload: " + payload);
        return sb.toString();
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
}
