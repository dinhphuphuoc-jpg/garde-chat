package edu.utah.uauthorbot.rasamodel;

import java.util.LinkedList;
import java.util.List;

public class Response implements IRasaBaseModel{
    private String utter;
    private String text;
    private List<ResponseButton> buttons;

    @Override
    public String toYaml() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("  "+utter+":");
        sb.append("\n");
        sb.append("  - text: > " );
        sb.append("\n");
        sb.append("      " + text );
        if (this.getButtons().size() > 0) {
            sb.append("\n");
            sb.append("    buttons:" );
            for (ResponseButton button: buttons) {
                sb.append(button.toYaml());
            }
        }
        return sb.toString();
    }

    public Response() {
    }

    public String getUtter() {
        return utter;
    }

    public void setUtter(String utter) {
        this.utter = utter;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<ResponseButton> getButtons() {
        if (buttons == null) {
            buttons = new LinkedList<>();
        }
        return buttons;
    }

}
