package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;

import java.util.Map;

public interface RedcapService {
    Map<String, Object> getRedcapRecord(String serverApiUrl, String ApiToken, String recordId);
    void setRedcapRecord(String serverApiUrl, String apiToken, String recordId, Map<String, Object> record);
}
