package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.actions.ActionResponse;

import java.util.concurrent.CompletableFuture;

public interface CallbackService {
    void addToCallbackQueue(String chatbotSessionId);
    void deleteCallback(String chatbotSessionId);
    void executeCallback(String chatbotSessionId);
}
