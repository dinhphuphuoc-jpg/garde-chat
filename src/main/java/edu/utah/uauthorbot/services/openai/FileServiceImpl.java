package edu.utah.uauthorbot.services.openai;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.enums.OpenaiFilePurpose;
import edu.utah.uauthorbot.model.openai.chatgpt.*;
import edu.utah.uauthorbot.services.Serialization;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Map;

@Service
public class FileServiceImpl implements FileService {

    @Autowired
    OkHttpClient client;
    @Autowired
    Serialization serialization;
    @Autowired
    ObjectMapper objectMapper;

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public ChatCompletionChunk postCompletion(ChatCompletionRequest chatCompletionRequest, String apiKey) throws Exception {

        // Build the FormBody object
        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");

        RequestBody requestBody = RequestBody.create( serialization.serializePojo(chatCompletionRequest), mediaType);


        // Create a POST request to the OpenAI API for file upload
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(requestBody)
                .build();
        try {

            // Execute the request and handle the response
            Call call = client.newCall(request);
            Response response = call.execute();
            String responseBody = response.body().string();

            ChatCompletionChunk chatCompletionChunk = this.serialization.deserializeFromJson(responseBody, ChatCompletionChunk.class);
            return chatCompletionChunk;
        } catch (Exception ex) {
            ChatCompletionChunk chatCompletionChunk = new ChatCompletionChunk();
            logger.error("Error calling the ChatGPT api. ", ex);
            ChatCompletionChoice choice = new ChatCompletionChoice();
            choice.setMessage( new CompletionMessage() );
            choice.getMessage().setContent("Something went wrong with the chatgpt api. Try again!");
            chatCompletionChunk.getChoices().add(choice);
            return chatCompletionChunk;
        }

    }

    @Override
    public String postCompletionLegacy(ChatGptCompletionLegacy chatGptCompletionLegacy, String apiKey) throws Exception {

        // Build the FormBody object
        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");

        RequestBody requestBody = RequestBody.create(serialization.serializePojo(chatGptCompletionLegacy), mediaType);

        // Create a POST request to the OpenAI API for file upload
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/completions")
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(requestBody)
                .build();

        // Execute the request and handle the response
        Call call = client.newCall(request);
        Response response = call.execute();
        String responseBody = response.body().string();

        // Print the response
        return responseBody;

    }

    @Override
    public boolean createFileWithOpenAi(ChatbotKnowledge chatbotKnowledge) throws Exception {
        if (chatbotKnowledge.getOpenaiFileId() != null && !chatbotKnowledge.getOpenaiFileId().isEmpty()) {
            // do not create a new file if the ID already exist
            return false;
        }

        String purpose = "assistants";
        if (chatbotKnowledge.getOpenaiPurpose() !=  null)
            switch (chatbotKnowledge.getOpenaiPurpose()) {
                case assistants:
                    purpose = "assistants";
                    break;
                case assistants_output:
                    purpose = "assistants_output";
                    break;
                default:
                    purpose = "assistants";
                    break;
            }

        String filename = chatbotKnowledge.getId() +".txt";

        RequestBody body = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("purpose", purpose)
                .addFormDataPart("file", filename,
                        RequestBody.create(chatbotKnowledge.getKnowledgeText(),
                                MediaType.parse("text/plain")))
                .build();

        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/files")
                .method("POST", body)
                .addHeader("Authorization", "Bearer " + chatbotKnowledge.getChatbot().getOpenAiApiKey())
                .build();

        // Execute the request and handle the response
        Call call = client.newCall(request);
        Response response = call.execute();
        String responseBody = response.body().string();
        Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);

        chatbotKnowledge.setOpenaiFileId((String)responseMap.get("id"));
        chatbotKnowledge.setOpenaiFileName((String)responseMap.get("filename"));
        chatbotKnowledge.setOpenaiBytes( new Long(  (Integer)responseMap.get("bytes")) );
        chatbotKnowledge.setOpenaiCreatedAt( new Long((Integer)responseMap.get("created_at")) );
        chatbotKnowledge.setSynchronizedWithOpenai(true);

        return true;
    }

    @Override
    public boolean deleteFileWithOpenAi(String fileId, String apiKey) throws Exception {
        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/files/" + fileId)
                .delete()
                .addHeader("Authorization", "Bearer " + apiKey)
                .build();

        // Execute the request and handle the response
        Call call = client.newCall(request);
        Response response = call.execute();
        String responseBody = response.body().string();
        Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);

        boolean result = responseMap.containsKey("deleted") ? (boolean)responseMap.get("deleted") : false;
        return result;
    }
}
