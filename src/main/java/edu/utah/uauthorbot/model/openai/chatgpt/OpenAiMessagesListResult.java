package edu.utah.uauthorbot.model.openai.chatgpt;

import java.util.List;

public class OpenAiMessagesListResult {
    private String object;
    private List<OpenAiMessage> data;
    private String first_id;
    private String last_id;
    private Boolean has_more;


    public OpenAiMessagesListResult() {
    }

    public String getObject() {
        return object;
    }

    public void setObject(String object) {
        this.object = object;
    }

    public List<OpenAiMessage> getData() {
        return data;
    }

    public void setData(List<OpenAiMessage> data) {
        this.data = data;
    }

    public String getFirst_id() {
        return first_id;
    }

    public void setFirst_id(String first_id) {
        this.first_id = first_id;
    }

    public String getLast_id() {
        return last_id;
    }

    public void setLast_id(String last_id) {
        this.last_id = last_id;
    }

    public Boolean getHas_more() {
        return has_more;
    }

    public void setHas_more(Boolean has_more) {
        this.has_more = has_more;
    }
}
