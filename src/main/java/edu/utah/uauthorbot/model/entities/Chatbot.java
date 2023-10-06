package edu.utah.uauthorbot.model.entities;

import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.NodeTransition;
import org.hibernate.annotations.Type;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "chatbot")
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
public class Chatbot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;

    @Column(columnDefinition="TEXT")
    private String content;
    @Column(name = "rasa_server_url", nullable = true)
    private String rasaServerUrl;
    @Column(unique = true, nullable = false)
    private String urlId;
    @Column
    private String openAiApiKey;

    @Column(columnDefinition="TEXT")
    private String propertiesJson;

    @Column(columnDefinition="TEXT")
    private String chatNodesJson;

    @Column(columnDefinition="TEXT")
    private String nodeTransitionsJson;


    public Chatbot() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    public String getRasaServerUrl() {
        return rasaServerUrl;
    }

    public void setRasaServerUrl(String rasaServerUrl) {
        this.rasaServerUrl = rasaServerUrl;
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

    public String getPropertiesJson() {
        return propertiesJson;
    }

    public void setPropertiesJson(String propertiesJson) {
        this.propertiesJson = propertiesJson;
    }

    public String getChatNodesJson() {
        return chatNodesJson;
    }

    public void setChatNodesJson(String chatNodesJson) {
        this.chatNodesJson = chatNodesJson;
    }

    public String getNodeTransitionsJson() {
        return nodeTransitionsJson;
    }

    public void setNodeTransitionsJson(String nodeTransitionsJson) {
        this.nodeTransitionsJson = nodeTransitionsJson;
    }
}
