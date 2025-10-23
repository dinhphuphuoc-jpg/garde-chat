package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ChatbotDescriptor {
    private String id;
    private String title;
    private String content;
    private String urlId;
    private String openAiApiKey;
    private Properties properties;
    private List<ChatNode> chatNodes;
    private List<NodeTransition> nodeTransitions;
    private TwilioAccount twilioAccount;
    private RedcapAccount redcapAccount;
    private String description;
    private List<String> custodianSet;

    private boolean editable;
    private String editCheckoutInfo;
    private Date editCheckoutDate;

    public ChatbotDescriptor() {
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

    public List<String> getCustodianSet() {
        if (custodianSet == null)
            custodianSet = new ArrayList<>();
        return custodianSet;
    }
    public void setCustodianSet(List<String> custodianSet) {
        this.custodianSet = custodianSet;
    }

    public List<NodeTransition> getNodeTransitions() {
        if (nodeTransitions == null)
            nodeTransitions = new ArrayList<>();
        return nodeTransitions;
    }

    public void setNodeTransitions(List<NodeTransition> nodeTransitions) {
        this.nodeTransitions = nodeTransitions;
    }

    public TwilioAccount getTwilioAccount() {
        return twilioAccount;
    }

    public void setTwilioAccount(TwilioAccount twilioAccount) {
        this.twilioAccount = twilioAccount;
    }

    public RedcapAccount getRedcapAccount() {
        return redcapAccount;
    }

    public void setRedcapAccount(RedcapAccount redcapAccount) {
        this.redcapAccount = redcapAccount;
    }

    public boolean isEditable() {
        return editable;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    public String getEditCheckoutInfo() {
        return editCheckoutInfo;
    }

    public void setEditCheckoutInfo(String editCheckoutInfo) {
        this.editCheckoutInfo = editCheckoutInfo;
    }

    public Date getEditCheckoutDate() {
        return editCheckoutDate;
    }

    public void setEditCheckoutDate(Date editCheckoutDate) {
        this.editCheckoutDate = editCheckoutDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
