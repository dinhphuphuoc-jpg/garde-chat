package edu.utah.uauthorbot.model.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.NodeTransition;
import edu.utah.uauthorbot.model.Properties;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "chatbot")
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
public class Chatbot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
//    @Lob
    @Column(columnDefinition="TEXT")
    private String content;
    @Column(name = "rasa_server_url", nullable = true)
    private String rasaServerUrl;
    @Column(unique = true, nullable = false)
    private String urlId;
    @Transient
    private List<ChatNode> chatNodes;
    @Transient
    private List<NodeTransition> nodeTransitions;

    @JsonIgnore
//    @Lob
    @Column(columnDefinition="TEXT")
    private String propertiesJson;
//
//    @OneToMany(mappedBy = "chatbot", cascade = CascadeType.ALL)
//    private Set<ChatbotCustodian> chatbotCustodianSet = new HashSet<>();
//

    @Transient
    private Properties properties;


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

    public List<ChatNode> getChatNodes() {
        return chatNodes;
    }

    public void setChatNodes(List<ChatNode> chatNodes) {
        this.chatNodes = chatNodes;
    }

    public List<NodeTransition> getNodeTransitions() {
        return nodeTransitions;
    }

    public void setNodeTransitions(List<NodeTransition> nodeTransitions) {
        this.nodeTransitions = nodeTransitions;
    }

    public String getPropertiesJson() {
        return propertiesJson;
    }

    public void setPropertiesJson(String propertiesJson) {
        this.propertiesJson = propertiesJson;
    }

    public Properties getProperties() {
        return properties;
    }

    public void setProperties(Properties properties) {
        this.properties = properties;
    }

//    public Set<ChatbotCustodian> getChatbotCustodianSet() {
//        return chatbotCustodianSet;
//    }
//
//    public void setChatbotCustodianSet(Set<ChatbotCustodian> chatbotCustodianSet) {
//        this.chatbotCustodianSet = chatbotCustodianSet;
//    }
}
