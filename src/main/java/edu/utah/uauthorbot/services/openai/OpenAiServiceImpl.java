package edu.utah.uauthorbot.services.openai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;
import edu.utah.uauthorbot.model.openai.chatgpt.*;
import edu.utah.uauthorbot.model.openai.chatgpt.enums.RunStatus;
import edu.utah.uauthorbot.services.DescriptorService;
import edu.utah.uauthorbot.services.Serialization;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * Creates an OpenAiThread.
     *
     * @param apiKey The API key used for authentication.
     * @return An OpenAiThread object representing the created thread, or null if the thread creation failed.
     */
    @Override
    public OpenAiThread createOpenAiThread(String apiKey) {
        OpenAiThread openAiThread = null;
        RequestBody body = RequestBody.create("", MediaType.parse("application/json"));

        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/threads")
                .method("POST", body)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            openAiThread = objectMapper.readValue(responseBody, OpenAiThread.class);
        } catch (Exception ex) {
            logger.error("Unable to create thread with OpenAI.", ex);
        }
        return openAiThread;
    }

    /**
     * Retrieves an OpenAiThread from the OpenAI API.
     *
     * @param apiKey The API key used for authentication.
     * @param threadId The ID of the thread to retrieve.
     * @return An OpenAiThread object representing the retrieved thread, or null if the retrieval failed.
     */
    @Override
    public OpenAiThread getOpenAiThread(String apiKey, String threadId) {
        OpenAiThread openAiThread = null;

        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/threads/" + threadId)
                .get()
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            openAiThread = objectMapper.readValue(responseBody, OpenAiThread.class);
        } catch (Exception ex) {
            logger.error("Unable to create thread with OpenAI.", ex);
        }
        return openAiThread;
    }



    @Override
    public boolean deleteOpenAiThread(String openAiThreadId, String apiKey) {
        if (openAiThreadId == null || openAiThreadId.isBlank())
            return true;
        OpenAiThread openAiThread = null;
        RequestBody body = RequestBody.create("", MediaType.parse("application/json"));

        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/threads/" + openAiThreadId)
                .method("DELETE", body)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);

        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);

            boolean deletedStatus = (Boolean)responseMap.get("deleted");
            return deletedStatus;
        } catch (Exception ex) {
            logger.error("Unable to delete thread with OpenAI.", ex);
        }
        return false;
    }

    @Override
    public OpenAiMessage appendOpenAiMessageToThread(String userText, String threadId, String apiKey) throws ChatbotException {
        OpenAiMessage openAiMessage = null;
        Map<String, Object> messageCreateRequestMap = new HashMap<>();
        messageCreateRequestMap.put("role", "user");
        messageCreateRequestMap.put("content", userText);

        RequestBody requestBody = RequestBody.create(serialization.serializePojo(messageCreateRequestMap), MediaType.parse("application/json"));

        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/threads/"+threadId+"/messages")
                .method("POST", requestBody)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            openAiMessage = objectMapper.readValue(responseBody, OpenAiMessage.class);

        } catch (Exception ex) {
            logger.error("Unable to create thread with OpenAI.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR, ex.getMessage());
        }
        return openAiMessage;
    }

    @Override
    public String runThread(String threadId, String chatNodeId, String additionalInstructions, String assistantId, String apiKey) throws ChatbotException {

        //create a run
        OpenAiRun openAiRun = createOpenAiRun(threadId, assistantId, additionalInstructions, apiKey);

        //log openairun
        String runId = openAiRun.getId();

        //monitor the run until is done
        while (true) {
            openAiRun = retrieveRun(threadId, runId, apiKey);
            //log openairun

            if (openAiRun.getStatus() != RunStatus.queued && openAiRun.getStatus() != RunStatus.in_progress)
                break;

            try {
                Thread.sleep(1000);
            } catch (Exception ex) {
                logger.error("Error getting the running a thread.");
                throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR, ex.getMessage() );
            }
        }


        //get the message from the thread for the run
        if (openAiRun.getStatus() == RunStatus.completed) {
            List<OpenAiMessage> messages = retrieveMessages(openAiRun.getThread_id(), apiKey);
//            return messages.get(0).getContent().toString();
            String resultString = messages.get(0).getContent().get(0).getText().getValue();

            return resultString.replaceAll("\\【.*?\\】", "");
        }
        throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR);
    }

    private OpenAiRun retrieveRun(String threadId, String runId, String apiKey) {
        RequestBody body = RequestBody.create("", MediaType.parse("application/json"));
        OpenAiRun openAiRun = null;

        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/threads/"+threadId+"/runs/"+runId)
                .get()//.method("GET", body)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            openAiRun = objectMapper.readValue(responseBody, OpenAiRun.class);

        } catch (Exception ex) {
            logger.error("Unable to create thread with OpenAI.", ex);
        }
        return openAiRun;
    }

    private List<OpenAiMessage> retrieveMessages(String threadId, String apiKey) {
        OpenAiMessagesListResult openAiMessages = null;

        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/threads/"+threadId+"/messages")
                .get()
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            openAiMessages = objectMapper.readValue(responseBody, OpenAiMessagesListResult.class);

        } catch (Exception ex) {
            logger.error("Unable to create thread with OpenAI.", ex);
        }
        return openAiMessages.getData();
    }


    private OpenAiRun createOpenAiRun(String threadId, String assistantId, String additionalInstructions, String apiKey) throws ChatbotException {
        Map<String, Object> parametersMap = new HashMap<>();
        parametersMap.put("assistant_id", assistantId);
        if (additionalInstructions != null && !additionalInstructions.isBlank())
            parametersMap.put("additional_instructions", additionalInstructions);

        String jsonString = null;
        try {
            jsonString = objectMapper.writeValueAsString(parametersMap);
        } catch (JsonProcessingException ex) {
            logger.error("Unable to create thread with OpenAI.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR, ex.getMessage());
        }

        RequestBody body = RequestBody.create(jsonString, MediaType.parse("application/json; charset=utf-8"));
        OpenAiRun openAiRun = null;


        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/threads/"+threadId+"/runs")
                .method("POST", body)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v1")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            openAiRun = objectMapper.readValue(responseBody, OpenAiRun.class);

        } catch (Exception ex) {
            logger.error("Unable to create thread with OpenAI.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR, ex.getMessage());
        }
        return openAiRun;

    }

    @Override
    public boolean createFileWithOpenAi(ChatbotKnowledge chatbotKnowledge) throws ChatbotException {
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
        try {
            Call call = httpClient.newCall(request);
            Response response = call.execute();
            String responseBody = response.body().string();
            Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);


            chatbotKnowledge.setOpenaiFileId((String) responseMap.get("id"));
            chatbotKnowledge.setOpenaiFileName((String) responseMap.get("filename"));
            chatbotKnowledge.setOpenaiBytes(Long.valueOf((Integer) responseMap.get("bytes")));
            chatbotKnowledge.setOpenaiCreatedAt(Long.valueOf((Integer) responseMap.get("created_at")));
            chatbotKnowledge.setSynchronizedWithOpenai(true);
            return true;
        } catch (IOException e) {
            logger.error("Error creating file with OpenAi", e);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR, e.getMessage());
        }

    }

    @Override
    public boolean deleteFileWithOpenAi(String fileId, String apiKey) throws ChatbotException {
        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/files/" + fileId)
                .delete()
                .addHeader("Authorization", "Bearer " + apiKey)
                .build();

        try {
            // Execute the request and handle the response
            Call call = httpClient.newCall(request);
            Response response = call.execute();
            String responseBody = response.body().string();
            Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);

            boolean result = responseMap.containsKey("deleted") ? (boolean) responseMap.get("deleted") : false;
            return result;
        } catch (Exception ex) {
            logger.error("Error at deleting file with Open AI. ", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR, ex.getMessage());
        }
    }




    /*ASSISTANTS*/
    @Override
    public boolean createAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws ChatbotException {
        return createOrUpdateAssistantWithOpenAi(openAiAssistant, false);
    }

    @Override
    public boolean updateAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws ChatbotException {
        return createOrUpdateAssistantWithOpenAi(openAiAssistant, true);
    }


    @Override
    public boolean deleteAssistantWithOpenAi(OpenAiAssistant openAiAssistant) throws ChatbotException {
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
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private boolean createOrUpdateAssistantWithOpenAi(OpenAiAssistant openAiAssistant, boolean isUpdate) throws ChatbotException {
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


        String jsonString = null;
        try {
            jsonString = objectMapper.writeValueAsString(parametersMap);
        } catch (JsonProcessingException e) {
            logger.error("Error at Creating the ChatbotAssistant.", e.getMessage());
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR, e.getMessage());
        }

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

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return true;
    }


}
