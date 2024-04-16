package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotExportImportDescriptor;

import java.util.List;

public interface ChatbotService {
    List<ChatbotDescriptor> getChatbots();
    ChatbotDescriptor getChatbotById(Long id, boolean enforceCustodianshipCheck) throws ChatbotException;
    Long getChatbotIdByUrlId(String urlId);
    Long createChatbot(ChatbotDescriptor chatbot) throws ChatbotException;
    void updateChatbot(ChatbotDescriptor chatbot) throws ChatbotException;
    ChatbotExportImportDescriptor generateChatbotExport(Long id) throws ChatbotException;
    void importChatbot(Long chatbotId, ChatbotExportImportDescriptor descriptor, boolean enforceCustodianshipCheck) throws ChatbotException;
}

