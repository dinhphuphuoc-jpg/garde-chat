package edu.utah.uauthorbot.services;

public interface CallbackService {
    void addToCallbackQueue(String chatbotSessionId, Integer delayMinutes);
    void deleteCallback(String chatbotSessionId);
    void executeCallback(String chatbotSessionId);
}
