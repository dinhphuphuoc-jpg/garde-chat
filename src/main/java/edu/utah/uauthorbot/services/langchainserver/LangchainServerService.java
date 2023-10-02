package edu.utah.uauthorbot.services.langchainserver;

import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;

public interface LangchainServerService {
    String postCompletion(ChatCompletionRequest chatCompletionRequest, String localDatabaseName, boolean restrictToLocalKnowledge, String apiKey, Long chatbotId) throws Exception;
    String generateVectorizedChatbotKnowledge(ChatbotKnowledge chatbotKnowledge) throws Exception;
}
