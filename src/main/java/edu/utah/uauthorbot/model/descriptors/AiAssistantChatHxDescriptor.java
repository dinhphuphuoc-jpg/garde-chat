package edu.utah.uauthorbot.model.descriptors;


import java.util.ArrayList;
import java.util.List;

public class AiAssistantChatHxDescriptor {
    private AiAssistantDescriptor aiAssistant;
    private List<ChatbotSessionDescriptor> chatbotSessions;

    public AiAssistantChatHxDescriptor() {

    }

    public AiAssistantDescriptor getAiAssistant() {
        return aiAssistant;
    }

    public void setAiAssistant(AiAssistantDescriptor aiAssistant) {
        this.aiAssistant = aiAssistant;
    }

    public List<ChatbotSessionDescriptor> getChatbotSessions() {
        if (chatbotSessions == null)
            chatbotSessions = new ArrayList<>();
        return chatbotSessions;
    }

    public void setChatbotSessions(List<ChatbotSessionDescriptor> chatbotSessions) {
        this.chatbotSessions = chatbotSessions;
    }
}
