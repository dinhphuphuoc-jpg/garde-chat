package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;

public interface DescriptorService {
    ChatbotDescriptor buildChatbotDescriptor(Chatbot chatbot);
    Chatbot buildChatbot(ChatbotDescriptor chatbotDescriptor);

    OpenAiAssistant buildOpenAiAssistant(OpenAiAssistantDescriptor openAiAssistantDescriptor);
    OpenAiAssistantDescriptor buildOpenAiAssistantDescriptor(OpenAiAssistant openAiAssistant);
}
