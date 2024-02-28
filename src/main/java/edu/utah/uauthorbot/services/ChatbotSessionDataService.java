package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;

import java.util.List;
import java.util.Map;

public interface ChatbotSessionDataService {
    List<Map<String, Object>> getChatbotSessionData(Long chatbotId) throws ChatbotException;
    Map<String, String> getChatbotSessionCsvData(Long chatbotId, String filterId) throws ChatbotException;
}