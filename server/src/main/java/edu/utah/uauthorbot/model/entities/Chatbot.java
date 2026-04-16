package edu.utah.uauthorbot.model.entities;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utah.uauthorbot.config.ApplicationContextProvider;
import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.model.descriptors.LLMModelConfigDescriptor;
import edu.utah.uauthorbot.services.Serialization;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JavaType;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "chatbot")
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
public class Chatbot {
    @Id
    private String id;

    @Column
    private String title;

    @Column(columnDefinition="TEXT")
    private String content;
    @Column(unique = true, nullable = false)
    private String urlId;
    @Column
    private String openAiApiKey;

    @Column(name="properties_json", columnDefinition="TEXT")
    private String properties;

    @Column(name="chat_nodes_json", columnDefinition="TEXT")
    private String chatNodes;

    @Column(name="node_transitions_json", columnDefinition="TEXT")
    private String nodeTransitions;

    @Column(name="twilio_account_json", columnDefinition="TEXT")
    private String twilioAccount;

    @Column(name="redcap_account_json", columnDefinition="TEXT")
    private String redcapAccount;

    @Column(name="local_llm_model_config_json", columnDefinition="TEXT")
    private String LocalLlmModelConfig;


    @Column(columnDefinition="TEXT")
    private String description;

    @Column
    private Long createTs;

    @Column
    private Long updateTs;


    public Chatbot() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getUrlId() {
        return urlId;
    }

    public void setUrlId(String urlId) {
        this.urlId = urlId;
    }

    public String getOpenAiApiKey() {
        return openAiApiKey;
    }

    public void setOpenAiApiKey(String openAiApiKey) {
        this.openAiApiKey = openAiApiKey;
    }

    public Properties getProperties() {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        return serialization.deserializeFromJson(this.properties, Properties.class);
    }

    public void setProperties(Properties properties) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        this.properties = serialization.serializePojo(properties);
    }

    public List<ChatNode> getChatNodes() {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        return serialization.deserializeListFromJson(this.chatNodes, ChatNode.class);
    }

    public void setChatNodes(List<ChatNode> chatNodes) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        this.chatNodes = serialization.serializePojo(chatNodes);
    }

    public List<NodeTransition> getNodeTransitions() {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        return serialization.deserializeListFromJson(this.nodeTransitions, NodeTransition.class);
    }

    public void setNodeTransitions(List<NodeTransition> nodeTransitions) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        this.nodeTransitions = serialization.serializePojo(nodeTransitions);
    }

    public TwilioAccount getTwilioAccount() {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        return serialization.deserializeFromJson(this.twilioAccount, TwilioAccount.class);
    }

    public void setTwilioAccount(TwilioAccount twilioAccount) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        this.twilioAccount = serialization.serializePojo(twilioAccount);
    }

    public RedcapAccount getRedcapAccount() {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        return serialization.deserializeFromJson(this.redcapAccount, RedcapAccount.class);
    }

    public void setRedcapAccount(RedcapAccount redcapAccount) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        this.redcapAccount = serialization.serializePojo(redcapAccount);
    }

    public List<LLMModelConfigDescriptor> getLocalLlmModelConfig() {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        List<LLMModelConfigDescriptor> returnList = serialization.deserializeListFromJson(this.LocalLlmModelConfig, LLMModelConfigDescriptor.class);
        return returnList;


    }

    public void setLocalLlmModelConfig(List<LLMModelConfigDescriptor> LocalLlmModelConfig) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        this.LocalLlmModelConfig = serialization.serializePojo(LocalLlmModelConfig);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getCreateTs() {
        if (createTs == null) {return null;}
        return Instant.ofEpochMilli(createTs);
    }

    public void setCreateTs(Instant createTs) {
        if (createTs == null) {this.createTs = null; return;}
        this.createTs = createTs.toEpochMilli();
    }

    public Instant getUpdateTs() {
        if (updateTs == null) {return null;}
        return Instant.ofEpochMilli(updateTs);
    }

    public void setUpdateTs(Instant updateTs) {
        if (updateTs == null) {this.updateTs = null; return;}
        this.updateTs = updateTs.toEpochMilli();
    }
}
