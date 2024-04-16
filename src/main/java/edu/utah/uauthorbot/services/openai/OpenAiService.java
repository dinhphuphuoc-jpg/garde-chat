package edu.utah.uauthorbot.services.openai;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;
import edu.utah.uauthorbot.model.openai.chatgpt.OpenAiMessage;
import edu.utah.uauthorbot.model.openai.chatgpt.OpenAiThread;

public interface OpenAiService {

    /*Files*/
    boolean createFileWithOpenAi(ChatbotKnowledge chatbotKnowledge) throws ChatbotException;
    boolean deleteFileWithOpenAi(String fileId, String apiKey) throws ChatbotException;

    /*ASSISTANTS*/
    boolean createAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws ChatbotException;
    boolean updateAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws ChatbotException;
    boolean deleteAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws ChatbotException;
    boolean deleteAssistantWithOpenAi(String openaiId, String apiKey) throws ChatbotException;

    OpenAiThread createOpenAiThread(String apiKey);
    OpenAiThread getOpenAiThread(String apiKey, String threadId);
    boolean deleteOpenAiThread(String openAiThreadId, String apiKey);

    OpenAiMessage appendOpenAiMessageToThread(String userText, String threadId, String apiKey) throws ChatbotException;
    String runThread(ChatbotSession chatbotSession, OpenAiThread openAiThread, String chatNodeId, String additionalInstructions, String assistantId, String apiKey) throws ChatbotException;
    void deleteOpenAiThreadLogBySessionId(String chatbotSessionId);

}
