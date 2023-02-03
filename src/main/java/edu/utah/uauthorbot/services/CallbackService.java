package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;

public interface CallbackService {
    void addToCallbackQueue(String chatbotSessionId);
    void deleteCallback(String chatbotSessionId);
    void executeCallback(String chatbotSessionId);
}
