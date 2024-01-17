package edu.utah.uauthorbot.services.openai;

import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionChunk;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatGptCompletionLegacy;

public interface OpenAiService {
    ChatCompletionChunk postCompletion(ChatCompletionRequest chatCompletionRequest, String apiKey) throws Exception;
    String postCompletionLegacy(ChatGptCompletionLegacy chatGptCompletionLegacy, String apiKey) throws Exception;

    /*Files*/
    boolean createFileWithOpenAi(ChatbotKnowledge chatbotKnowledge) throws Exception;
    boolean deleteFileWithOpenAi(String fileId, String apiKey) throws Exception;

    /*ASSISTANTS*/
    boolean createAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws Exception;
    boolean updateAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws Exception;
    boolean deleteAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws Exception;

}
