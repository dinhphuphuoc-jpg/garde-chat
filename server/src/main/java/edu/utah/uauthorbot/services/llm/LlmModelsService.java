package edu.utah.uauthorbot.services.llm;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.LlmModelsDescriptor;

public interface LlmModelsService {
    LlmModelsDescriptor getLlmModels() throws ChatbotException;
    void installModel(String modelName) throws ChatbotException;
    void uninstallModel(String modelName) throws ChatbotException;
}
