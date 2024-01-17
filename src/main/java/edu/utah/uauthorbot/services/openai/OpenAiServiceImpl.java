package edu.utah.uauthorbot.services.openai;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;
import edu.utah.uauthorbot.model.openai.chatgpt.*;
import edu.utah.uauthorbot.services.DescriptorService;
import edu.utah.uauthorbot.services.Serialization;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OpenAiServiceImpl implements OpenAiService {

    @Autowired
    OkHttpClient httpClient;
    @Autowired
    Serialization serialization;
    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    DescriptorService descriptorService;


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
            Call call = httpClient.newCall(request);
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
        Call call = httpClient.newCall(request);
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
        Call call = httpClient.newCall(request);
        Response response = call.execute();
        String responseBody = response.body().string();
        Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);

        chatbotKnowledge.setOpenaiFileId((String)responseMap.get("id"));
        chatbotKnowledge.setOpenaiFileName((String)responseMap.get("filename"));
        chatbotKnowledge.setOpenaiBytes( Long.valueOf((Integer)responseMap.get("bytes")) );
        chatbotKnowledge.setOpenaiCreatedAt( Long.valueOf((Integer)responseMap.get("created_at")) );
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
        Call call = httpClient.newCall(request);
        Response response = call.execute();
        String responseBody = response.body().string();
        Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);

        boolean result = responseMap.containsKey("deleted") ? (boolean)responseMap.get("deleted") : false;
        return result;
    }




    /*ASSISTANTS*/
    @Override
    public boolean createAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws Exception {
        return createOrUpdateAssistantWithOpenAi(openAiAssistant, false);
    }

    @Override
    public boolean updateAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws Exception {
        return createOrUpdateAssistantWithOpenAi(openAiAssistant, true);
    }


    @Override
    public boolean deleteAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws Exception {
        // construct RequestBody to send as POST data

        String openAiAssistantUrl = "https://api.openai.com/v1/assistants/" + openAiAssistant.getOpenaiId();

        Request request = new Request.Builder()
                .url(openAiAssistantUrl)
                .delete()
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " +openAiAssistant.getChatbot().getOpenAiApiKey())
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                if (response.code() == 404)
                    return true;
                throw new IOException("Unexpected code " + response);
            }

            // Get response body
            String responseBody = response.body().string();
            Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);

            String deletedIdResponse = (String)responseMap.get("id");
            boolean deleteResponse = (Boolean) responseMap.get("deleted");
            return deletedIdResponse.equals(openAiAssistant.getOpenaiId()) && deleteResponse;
        }
    }


    private boolean createOrUpdateAssistantWithOpenAi(OpenAiAssistant openAiAssistant, boolean isUpdate) throws Exception {
        // construct RequestBody to send as POST data
        Map<String, Object> parametersMap = new HashMap<>();
        parametersMap.put("model", openAiAssistant.getOpenaiModel());
        parametersMap.put("name", openAiAssistant.getOpenaiName());
        parametersMap.put("description", openAiAssistant.getOpenaiDescription());
        parametersMap.put("instructions", openAiAssistant.getOpenaiInstructions());

        parametersMap.put("tools", openAiAssistant.getOpenaiTools());
        if (openAiAssistant.getOpenaiFileIds() != null) {
            parametersMap.put("file_ids", openAiAssistant.getOpenaiFileIds());
        }
        if (openAiAssistant.getOpenaiMetadata() != null) {
            parametersMap.put("metadata", openAiAssistant.getOpenaiMetadata());
        }

        String jsonString = objectMapper.writeValueAsString(parametersMap);

        // Now use jsonString
        RequestBody requestBody = RequestBody.create(
                MediaType.parse("application/json; charset=utf-8"),
                jsonString
        );

        String openAiAssistantUrl = "https://api.openai.com/v1/assistants";
        String requestUrl = openAiAssistantUrl;
        if (isUpdate) {
            requestUrl += "/" + openAiAssistant.getOpenaiId();
        }

        Request request = new Request.Builder()
                .url(requestUrl)
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " +openAiAssistant.getChatbot().getOpenAiApiKey())
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            // Get response body
            String responseBody = response.body().string();
            Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);

            openAiAssistant.setOpenaiId((String)responseMap.get("id"));
            openAiAssistant.setOpenaiCreatedAt(Long.valueOf( (Integer)responseMap.get("created_at") ));

        }
        return true;
    }


}
