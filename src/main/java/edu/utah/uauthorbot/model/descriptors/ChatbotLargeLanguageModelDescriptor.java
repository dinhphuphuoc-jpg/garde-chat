package edu.utah.uauthorbot.model.descriptors;


import edu.utah.uauthorbot.model.entities.LargeLanguageModel;
import edu.utah.uauthorbot.model.enums.LlmType;
import edu.utah.uauthorbot.model.enums.MediaType;
import edu.utah.uauthorbot.model.llm.ChatGptCompletion;
import edu.utah.uauthorbot.model.llm.ChatGptCompletionLegacy;


public class ChatbotLargeLanguageModelDescriptor {
    private String id; //UUID that identifies the media id
    private Long chatbotId;
    private String name;
    private LlmType llmType;
    private ChatGptCompletion chatGptCompletion;
    private ChatGptCompletionLegacy chatGptCompletionLegacy;


    public ChatbotLargeLanguageModelDescriptor() {
    }

    public ChatbotLargeLanguageModelDescriptor(LargeLanguageModel largeLanguageModel) {
        this.id = largeLanguageModel.getId();
        this.chatbotId = largeLanguageModel.getChatbot().getId();
        this.name = largeLanguageModel.getName();
        this.llmType = largeLanguageModel.getLlmType();
        this.chatGptCompletion = largeLanguageModel.getChatGptCompletion();
        this.chatGptCompletionLegacy = largeLanguageModel.getChatGptCompletionLegacy();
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

    public ChatGptCompletion getChatGptCompletion() {
        return chatGptCompletion;
    }

    public void setChatGptCompletion(ChatGptCompletion chatGptCompletion) {
        this.chatGptCompletion = chatGptCompletion;
    }

    public ChatGptCompletionLegacy getChatGptCompletionLegacy() {
        return chatGptCompletionLegacy;
    }

    public void setChatGptCompletionLegacy(ChatGptCompletionLegacy chatGptCompletionLegacy) {
        this.chatGptCompletionLegacy = chatGptCompletionLegacy;
    }
}
