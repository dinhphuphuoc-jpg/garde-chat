package edu.utah.uauthorbot.model.openai.chatgpt;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;


public class OpenAiMessageContent {
    private String type;
//    private String value;
    private OpenAiTextMessageContent text;
//    private List<String> annotations;

    public OpenAiMessageContent() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }


    public OpenAiTextMessageContent getText() {
        return text;
    }

    public void setText(OpenAiTextMessageContent text) {
        this.text = text;
    }
}
