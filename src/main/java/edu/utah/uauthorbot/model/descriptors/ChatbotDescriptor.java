package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.NodeTransition;
import edu.utah.uauthorbot.model.Properties;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ChatbotDescriptor {
    private Long id;
    private String title;
    private String content;
    private String rasaServerUrl;
    private String urlId;
    private String openAiApiKey;
    private Properties properties;
    private List<ChatNode> chatNodes;
    private List<NodeTransition> nodeTransitions;

    public ChatbotDescriptor() {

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

    public Properties getProperties() {
        return properties;
    }

    public void setProperties(Properties properties) {
        this.properties = properties;
    }

    public List<ChatNode> getChatNodes() {
        if (chatNodes == null)
            chatNodes = new ArrayList<>();
        return chatNodes;
    }

    public void setChatNodes(List<ChatNode> chatNodes) {
        this.chatNodes = chatNodes;
    }

    public List<NodeTransition> getNodeTransitions() {
        if (nodeTransitions == null)
            nodeTransitions = new ArrayList<>();
        return nodeTransitions;
    }

    public void setNodeTransitions(List<NodeTransition> nodeTransitions) {
        this.nodeTransitions = nodeTransitions;
    }
}
