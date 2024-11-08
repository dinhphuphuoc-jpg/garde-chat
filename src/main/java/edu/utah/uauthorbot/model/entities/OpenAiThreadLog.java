package edu.utah.uauthorbot.model.entities;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utah.uauthorbot.model.enums.OpenAiThreadLogStatus;
import edu.utah.uauthorbot.model.openai.chatgpt.OpenAiThread;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "openai_thread_log")
public class OpenAiThreadLog {
    @Id
    private String openAiId; //UUID that identifies the callback attempt session id
    @Column
    private String chatbotSessionId;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private OpenAiThreadLogStatus status;
    @Column(name = "create_ts", nullable = false)
    private Date createTs;
    @Column
    private Date lastUsedTs;
    @Column
    private Date deletedTs;
    @Column
    private Integer tokensPrompt;
    @Column
    private Integer tokensCompletion;
    @Column(columnDefinition = "TEXT")
    private String openaiThreadContent;
    @Column
    private String chatbotNodeId;

    public OpenAiThreadLog() {
    }

    public OpenAiThreadLog(OpenAiThread openAiThread) {
        this.openAiId = openAiThread.getId();
        this.status = OpenAiThreadLogStatus.ACTIVE;
        this.createTs = new Date(openAiThread.getCreated_at());
        this.lastUsedTs = new Date(openAiThread.getCreated_at());
    }

    public String getOpenAiId() {
        return openAiId;
    }

    public void setOpenAiId(String openAiId) {
        this.openAiId = openAiId;
    }

    public String getChatbotSessionId() {
        return chatbotSessionId;
    }

    public void setChatbotSessionId(String chatbotSessionId) {
        this.chatbotSessionId = chatbotSessionId;
    }

    public void setOpenaiThreadContent(String openaiThreadContent) {
        this.openaiThreadContent = openaiThreadContent;
    }

    public OpenAiThreadLogStatus getStatus() {
        return status;
    }

    public void setStatus(OpenAiThreadLogStatus status) {
        this.status = status;
    }

    public Date getCreateTs() {
        return createTs;
    }

    public void setCreateTs(Date createTs) {
        this.createTs = createTs;
    }

    public Date getLastUsedTs() {
        return lastUsedTs;
    }

    public void setLastUsedTs(Date lastUsedTs) {
        this.lastUsedTs = lastUsedTs;
    }

    public Date getDeletedTs() {
        return deletedTs;
    }

    public void setDeletedTs(Date deletedTs) {
        this.deletedTs = deletedTs;
    }

    public Integer getTokensPrompt() {
        return tokensPrompt;
    }

    public void setTokensPrompt(Integer tokensPrompt) {
        this.tokensPrompt = tokensPrompt;
    }

    public Integer getTokensCompletion() {
        return tokensCompletion;
    }

    public void setTokensCompletion(Integer tokensCompletion) {
        this.tokensCompletion = tokensCompletion;
    }


    public Object getOpenaiThreadContent() {
        if (this.openaiThreadContent == null || this.openaiThreadContent.isBlank() )
            return null;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(this.openaiThreadContent, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing JSON", e);
        }
    }

    public void setOpenaiThreadContent(Object openaiThreadContent) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            this.openaiThreadContent = objectMapper.writeValueAsString(openaiThreadContent);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing JSON", e);
        }
    }

    public String getChatbotNodeId() {
        return chatbotNodeId;
    }

    public void setChatbotNodeId(String chatbotNodeId) {
        this.chatbotNodeId = chatbotNodeId;
    }
}
