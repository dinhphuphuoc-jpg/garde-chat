package edu.utah.uauthorbot.services.openai;

import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionChunk;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatGptCompletionLegacy;

public interface FileService {
    ChatCompletionChunk postCompletion(ChatCompletionRequest chatCompletionRequest, String apiKey) throws Exception;
    String postCompletionLegacy(ChatGptCompletionLegacy chatGptCompletionLegacy, String apiKey) throws Exception;

    boolean createFileWithOpenAi(ChatbotKnowledge chatbotKnowledge) throws Exception;
    boolean deleteFileWithOpenAi(String fileId, String apiKey) throws Exception;

}
