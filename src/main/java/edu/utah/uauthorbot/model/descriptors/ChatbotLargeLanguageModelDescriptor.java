package edu.utah.uauthorbot.model.descriptors;


import edu.utah.uauthorbot.model.entities.LargeLanguageModel;
import edu.utah.uauthorbot.model.enums.LlmType;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatGptCompletionLegacy;
//import edu.utah.uauthorbot.model.openai.langchain.LocalCompletionRequest;


public class ChatbotLargeLanguageModelDescriptor {
    private String id; //UUID that identifies the media id
    private Long chatbotId;
    private String name;
    private LlmType llmType;
    private ChatCompletionRequest chatCompletionRequest;
    private ChatGptCompletionLegacy chatGptCompletionLegacy;
    private String localKnowledgeName;
    private Boolean restrictToLocalKnowledgeOnly;


    public ChatbotLargeLanguageModelDescriptor() {
    }

    public ChatbotLargeLanguageModelDescriptor(LargeLanguageModel largeLanguageModel) {
        this.id = largeLanguageModel.getId();
        this.chatbotId = largeLanguageModel.getChatbot().getId();
        this.name = largeLanguageModel.getName();
        this.llmType = largeLanguageModel.getLlmType();
        this.chatCompletionRequest = largeLanguageModel.getChatGptCompletion();
        this.chatGptCompletionLegacy = largeLanguageModel.getChatGptCompletionLegacy();
        this.restrictToLocalKnowledgeOnly = largeLanguageModel.isRestrictToLocalKnowledge();
        this.localKnowledgeName = largeLanguageModel.getLocalKnowledgeName();
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getChatbotId() {
        return chatbotId;
    }

    public void setChatbotId(Long chatbotId) {
        this.chatbotId = chatbotId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LlmType getLlmType() {
        return llmType;
    }

    public void setLlmType(LlmType llmType) {
        this.llmType = llmType;
    }

    public ChatCompletionRequest getChatGptCompletion() {
        return chatCompletionRequest;
    }

    public void setChatGptCompletion(ChatCompletionRequest chatCompletionRequest) {
        this.chatCompletionRequest = chatCompletionRequest;
    }

    public ChatGptCompletionLegacy getChatGptCompletionLegacy() {
        return chatGptCompletionLegacy;
    }

    public void setChatGptCompletionLegacy(ChatGptCompletionLegacy chatGptCompletionLegacy) {
        this.chatGptCompletionLegacy = chatGptCompletionLegacy;
    }

    public ChatCompletionRequest getChatCompletionRequest() {
        return chatCompletionRequest;
    }

    public void setChatCompletionRequest(ChatCompletionRequest chatCompletionRequest) {
        this.chatCompletionRequest = chatCompletionRequest;
    }

    public String getLocalKnowledgeName() {
        return localKnowledgeName;
    }

    public void setLocalKnowledgeName(String localKnowledgeName) {
        this.localKnowledgeName = localKnowledgeName;
    }

    public Boolean isRestrictToLocalKnowledgeOnly() {
        return restrictToLocalKnowledgeOnly;
    }

    public void setRestrictToLocalKnowledgeOnly(Boolean restrictToLocalKnowledgeOnly) {
        this.restrictToLocalKnowledgeOnly = restrictToLocalKnowledgeOnly;
    }
}
