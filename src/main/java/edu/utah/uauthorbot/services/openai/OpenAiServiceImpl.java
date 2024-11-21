package edu.utah.uauthorbot.services.openai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.entities.*;
import edu.utah.uauthorbot.model.enums.OpenAiAssetType;
import edu.utah.uauthorbot.model.enums.OpenAiThreadLogStatus;
import edu.utah.uauthorbot.model.openai.chatgpt.OpenAiMessage;
import edu.utah.uauthorbot.model.openai.chatgpt.OpenAiMessagesListResult;
import edu.utah.uauthorbot.model.openai.chatgpt.OpenAiRun;
import edu.utah.uauthorbot.model.openai.chatgpt.OpenAiThread;
import edu.utah.uauthorbot.model.openai.chatgpt.enums.RunStatus;
import edu.utah.uauthorbot.repository.ChatbotKnowledgeRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import edu.utah.uauthorbot.repository.OpenAiAssetRepository;
import edu.utah.uauthorbot.repository.OpenAiThreadLogRepository;
import edu.utah.uauthorbot.services.DescriptorService;
import edu.utah.uauthorbot.services.Serialization;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class OpenAiServiceImpl implements OpenAiService {

    private final OkHttpClient httpClient;
    private final Serialization serialization;
    private final ObjectMapper objectMapper;
    private final OpenAiThreadLogRepository openAiThreadLogRepository;
    private final DescriptorService descriptorService;
    private final ChatbotSessionRepository chatbotSessionRepository;
    private final OpenAiAssetRepository openAiAssetRepository;
    private final ChatbotKnowledgeRepository chatbotKnowledgeRepository;
    @Value("${maxAgeInMinutesOfOpenAiThreads}")
    private int maxAgeInMinutesOfOpenAiThreads;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public OpenAiServiceImpl(
            OkHttpClient httpClient,
            Serialization serialization,
            ObjectMapper objectMapper,
            OpenAiThreadLogRepository openAiThreadLogRepository,
            DescriptorService descriptorService,
            ChatbotSessionRepository chatbotSessionRepository,
            OpenAiAssetRepository openAiAssetRepository, ChatbotKnowledgeRepository chatbotKnowledgeRepository) {
        this.httpClient = httpClient;
        this.serialization = serialization;
        this.objectMapper = objectMapper;
        this.openAiThreadLogRepository = openAiThreadLogRepository;
        this.descriptorService = descriptorService;
        this.chatbotSessionRepository = chatbotSessionRepository;
        this.openAiAssetRepository = openAiAssetRepository;
        this.chatbotKnowledgeRepository = chatbotKnowledgeRepository;
    }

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
                .addHeader("OpenAI-Beta", "assistants=v2")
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
                .addHeader("OpenAI-Beta", "assistants=v2")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            if (response.code() == 404) {
                return null;
            } else if (response.code() == 200) {

                openAiThread = objectMapper.readValue(responseBody, OpenAiThread.class);
                logger.info("Thread retrieved from open ai.", openAiThread.getId());
            } else {
                logger.error("Error at retrieving OpenAi Thread id=" + threadId + " http response code="+ response.code()+" :", responseBody);
            }
        } catch (Exception ex) {
            logger.error("Unable to retrieve thread from OpenAI, possibly no longer existing. " + ex.getMessage());
        }
        return openAiThread;
    }


    @Override
    public boolean deleteOpenAiThread(String openAiThreadId, String apiKey) {
        if (openAiThreadId == null || openAiThreadId.isBlank())
            return true;
        RequestBody body = RequestBody.create("", MediaType.parse("application/json"));

        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/threads/" + openAiThreadId)
                .method("DELETE", body)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v2")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);

        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
            if (response.code() == 200) {
                return (Boolean) responseMap.get("deleted");
            } else {
                logger.info("Unable to delete thread with OpenAI. Thread id=" + openAiThreadId + " http response code="+ response.code()+" :", responseBody);
                return false;
            }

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
                .addHeader("OpenAI-Beta", "assistants=v2")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            if (response.code() == 200) {
                openAiMessage = objectMapper.readValue(responseBody, OpenAiMessage.class);
            } else {
                logger.error("Unable to append message to thread. http request code:" + response.code(), responseBody);
            }

        } catch (Exception ex) {
            logger.error("Unable to create thread with OpenAI.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR, ex.getMessage());
        }
        return openAiMessage;
    }

    @Override
    public void deleteOpenAiThreadLogBySessionId(String chatbotSessionId) {
        OpenAiThreadLog openAiThreadLog = openAiThreadLogRepository.findOpenAiThreadLogByChatbotSessionId(chatbotSessionId);
        if (openAiThreadLog == null)
            return;
        openAiThreadLogRepository.deleteById(openAiThreadLog.getOpenAiId());
    }


    @Override
    public String runThread(ChatbotSession chatbotSession, OpenAiThread openAiThread, String chatNodeId, String additionalInstructions, String assistantId, String apiKey) throws ChatbotException {

        //create a run
        OpenAiRun openAiRun = createOpenAiRun(openAiThread.getId(), assistantId, additionalInstructions, apiKey);

        if (openAiRun == null) {
            logger.error("Error creating OpenAI run. It is possible the the assistant was not found in OpenAI.");
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR, "Unable to create OpenAI run. It is possible the the assistant was not found in OpenAI." );

        }

        createOrUpdateOpenAiThreadLogEntry(openAiRun, openAiThread, chatNodeId, chatbotSession, null );

        String runId = openAiRun.getId();

        //monitor the run until is done
        while (true) {
            openAiRun = retrieveRun(openAiThread.getId(), runId, apiKey);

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
            OpenAiMessagesListResult messagesListResult = retrieveMessages(openAiRun.getThread_id(), apiKey);
            //log the results
            createOrUpdateOpenAiThreadLogEntry(openAiRun, openAiThread, chatNodeId, chatbotSession, messagesListResult );

            String resultString = messagesListResult.getData().get(0).getContent().get(0).getText().getValue();

            return resultString.replaceAll("\\【.*?\\】", "");
        } else {
            String errorMessage = ((LinkedHashMap) openAiRun.getLast_error()).containsKey("message") ? ((LinkedHashMap) openAiRun.getLast_error()).get("message").toString() : openAiRun.getLast_error().toString();
            logger.error("Error getting the running a thread " + openAiRun.getThread_id() + ". Error message: " + errorMessage);
        }


        throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_ASSISTANT_EXECUTION_ERROR);
    }

    private void createOrUpdateOpenAiThreadLogEntry(OpenAiRun openAiRun, OpenAiThread openAiThread, String chatNodeId, ChatbotSession chatbotSession, OpenAiMessagesListResult messagesListResult) {
        Optional<OpenAiThreadLog> optionalOpenAiThreadLog = openAiThreadLogRepository.findById(openAiThread.getId());
        OpenAiThreadLog openAiThreadLog = optionalOpenAiThreadLog.isPresent() ? optionalOpenAiThreadLog.get() : new OpenAiThreadLog(openAiThread);

        if (openAiThreadLog.getStatus() == OpenAiThreadLogStatus.DELETED) {
            logger.error("Error when persisting OpenAiThreaLog Data");
        }
        openAiThreadLog.setOpenaiThreadContent(messagesListResult);
        openAiThreadLog.setChatbotNodeId(chatNodeId);
        openAiThreadLog.setChatbotSessionId(chatbotSession.getId());
        if (openAiRun.getUsage()!=null) {
            LinkedHashMap<String, Integer> usage = (LinkedHashMap<String, Integer>) openAiRun.getUsage();
            Integer completionTokens = usage.get("completion_tokens") != null ? usage.get("completion_tokens") : -1;
            Integer promptTokens = usage.get("prompt_tokens") != null ? usage.get("prompt_tokens") : -1;

            if (openAiThreadLog.getTokensCompletion() == null) {
                openAiThreadLog.setTokensCompletion(completionTokens);
            } else {
                openAiThreadLog.setTokensCompletion( openAiThreadLog.getTokensCompletion() + completionTokens);
            }

            if (openAiThreadLog.getTokensPrompt() == null) {
                openAiThreadLog.setTokensPrompt(promptTokens);
            } else {
                openAiThreadLog.setTokensPrompt( openAiThreadLog.getTokensPrompt() + promptTokens);
            }
        }
        openAiThreadLog.setLastUsedTs(new Date());
        openAiThreadLogRepository.save(openAiThreadLog);
    }

    /**
     * This method is scheduled to run based on the specified cron expression. It is responsible for closing inactive chatbot sessions by deleting the corresponding open AI thread
     * logs.
     */
    @Scheduled(cron = "${deleteOpenAiThreadsCron}")
    @Transactional
    public void scheduledCloseInactiveChatbotSessions() {
        logger.info("--BEGINNING OF CLEANING OLD OPEN AI THREAD LOGS --");

        openAiThreadLogRepository.findOpenAiThreadLogByStatus(OpenAiThreadLogStatus.ACTIVE)
                .stream()
                .filter(this::hasThreadExpired)
                .forEach(this::handleExpiredThread);

        logger.info("--FINISHED CLEANING OLD OPEN AI THREAD LOGS --");
    }

    private boolean hasThreadExpired(OpenAiThreadLog openAiThreadLog) {
        Instant expirationTime = openAiThreadLog.getLastUsedTs().toInstant().plus(maxAgeInMinutesOfOpenAiThreads, ChronoUnit.MINUTES);
        return Instant.now().isAfter(expirationTime);
    }

    private void handleExpiredThread(OpenAiThreadLog openAiThreadLog) {
        chatbotSessionRepository.findById(openAiThreadLog.getChatbotSessionId())
                .map(ChatbotSession::getChatbot)
                .map(Chatbot::getOpenAiApiKey)
                .filter(apiKey -> deleteOpenAiThread(openAiThreadLog.getOpenAiId(), apiKey))
                .ifPresent(apiKey -> updateOrDeleteThreadLog(openAiThreadLog));
    }

    private void updateOrDeleteThreadLog(OpenAiThreadLog openAiThreadLog) {
        if (openAiThreadLog.getChatbotSessionId().startsWith("demo-")) {
            openAiThreadLogRepository.deleteByOpenAiId(openAiThreadLog.getOpenAiId());
            openAiThreadLogRepository.delete(openAiThreadLog);
            logger.info("Deleted demo openai thread log id: " + openAiThreadLog.getOpenAiId());
        } else {
            openAiThreadLog.setStatus(OpenAiThreadLogStatus.DELETED);
            openAiThreadLog.setDeletedTs(new Date());
            openAiThreadLogRepository.save(openAiThreadLog);
            logger.info("Deleted openai thread id from open ai, thread stored in thread logs: " + openAiThreadLog.getOpenAiId());
        }
    }


    private OpenAiRun retrieveRun(String threadId, String runId, String apiKey) {
        OpenAiRun openAiRun = null;

        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/threads/"+threadId+"/runs/"+runId)
                .get()//.method("GET", body)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v2")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();

            if (response.code() == 200) {
                openAiRun = objectMapper.readValue(responseBody, OpenAiRun.class);
            } else {
                logger.error("Error retrieving openai run. RunId=" + runId + " http response code=" + response.code(), responseBody);
            }

        } catch (Exception ex) {
            logger.error("Unable to create thread with OpenAI.", ex);
        }
        return openAiRun;
    }

    private OpenAiMessagesListResult retrieveMessages(String threadId, String apiKey) {
        OpenAiMessagesListResult openAiMessages = null;

        // Build the request
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/threads/"+threadId+"/messages")
                .get()
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v2")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            if (response.code() == 200) {
                openAiMessages = objectMapper.readValue(responseBody, OpenAiMessagesListResult.class);
            } else {
                logger.error("Unable to retrieve messages from OpenAI thread. Thread id:" + threadId + " http response code: " + response.code(), responseBody);
            }

        } catch (Exception ex) {
            logger.error("Unable to retrieve messages from OpenAI thread. Thread id:" + threadId, ex);
        }
        return openAiMessages;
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
                .addHeader("OpenAI-Beta", "assistants=v2")
                .build();

        // Execute the request and handle the response
        Call call = httpClient.newCall(request);
        try {
            Response response = call.execute();
            String responseBody = response.body().string();
            if (response.code() == 200) {
                openAiRun = objectMapper.readValue(responseBody, OpenAiRun.class);
                logger.info("Created OpenAiRun for threadId="+threadId);
            } else {
                logger.error("Error at creating OpenAiRun for threadId=" +threadId +" http response code=" + response.code(), responseBody);
            }

        } catch (Exception ex) {
            logger.error("Unable to create OpenAiRun with OpenAI for threadId="+threadId, ex);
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

            if (response.code() == 200) {
                Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
                chatbotKnowledge.setOpenaiFileId((String) responseMap.get("id"));
                chatbotKnowledge.setOpenaiFileName((String) responseMap.get("filename"));
                chatbotKnowledge.setOpenaiBytes(Long.valueOf((Integer) responseMap.get("bytes")));
                chatbotKnowledge.setOpenaiCreatedAt(Long.valueOf((Integer) responseMap.get("created_at")));
                chatbotKnowledge.setSynchronizedWithOpenai(true);
                saveOpenAiAsset(chatbotKnowledge);
                logger.info("File successfully created with OpenAi.");
                return true;
            } else {
                logger.error("Error creating file with OpenAi for chatbotKnoledgeId="+chatbotKnowledge.getId()+" http response code="+response.code(), responseBody);
                return false;
            }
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
            if (response.code() == 200) {
                Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
                boolean result = responseMap.containsKey("deleted") ? (boolean) responseMap.get("deleted") : false;
                return result;
            } else {
                logger.error("Error deleting file with Open ai. File id: " + fileId +" http response code="+response.code(), responseBody);
                return false;
            }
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
        return deleteAssistantWithOpenAi(openAiAssistant.getOpenaiId(), openAiAssistant.getChatbot().getOpenAiApiKey());
    }

    @Override
    public boolean deleteAssistantWithOpenAi(String openaiId, String apiKey) throws ChatbotException {
        // construct RequestBody to send as POST data

        String openAiAssistantUrl = "https://api.openai.com/v1/assistants/" + openaiId;

        Request request = new Request.Builder()
                .url(openAiAssistantUrl)
                .delete()
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("OpenAI-Beta", "assistants=v2")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                if (response.code() == 404)
                    return true;
                throw new IOException("Unexpected code " + response);
            } else if (response.code() == 200) {

                // Get response body
                String responseBody = response.body().string();
                Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);

                String deletedIdResponse = (String) responseMap.get("id");
                boolean deleteResponse = (Boolean) responseMap.get("deleted");
                return deletedIdResponse.equals(openaiId) && deleteResponse;
            } else {
                logger.error("Error at deleting assistant with OpenAi. AssistantID:" + openaiId +" http response code=" + response.code(), response.body().string());
                return false;
            }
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



        List<String> knowledgeReferenceIds = openAiAssistant.getKnowledgeReferenceIds();
        List<String> openAiFileIds = new ArrayList<>();
        for (String knowledgeReferenceId : knowledgeReferenceIds) {
            ChatbotKnowledge chatbotKnowledge = chatbotKnowledgeRepository.findByReferenceIdAndChatbot(knowledgeReferenceId, openAiAssistant.getChatbot()).orElse(null);
            if (chatbotKnowledge != null && chatbotKnowledge.getReferenceId() != null) {
                openAiFileIds.add(chatbotKnowledge.getOpenaiFileId());
            }
        }
        openAiAssistant.setOpenaiFileIds(openAiFileIds);



        //here we need to create a vector store
        this.createOpenaiVectorStore(openAiAssistant);

        if (openAiAssistant.getOpenaiFileIds() != null) {
            Map<String, Object> toolResourcesMap = new HashMap<>();
            Map<String, String[]> openAiFileIdsMap = new HashMap<>();
            String[] vectorStoreArray = {openAiAssistant.getOpenaiVectorStoreId()};
            openAiFileIdsMap.put("vector_store_ids", vectorStoreArray);
            toolResourcesMap.put("file_search", openAiFileIdsMap);
            parametersMap.put("tool_resources", toolResourcesMap);

//            Map<String, String> toolsMap=new HashMap<>();
//            toolsMap.put("type", "file_search");
//
//            Object[] toolsMapArray = {toolsMap};
//            parametersMap.put("tools", toolsMap);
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
                .addHeader("OpenAI-Beta", "assistants=v2")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (response.code() == 200) {
                // Get response body
                String responseBody = response.body().string();
                Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
                openAiAssistant.setOpenaiId((String) responseMap.get("id"));
                openAiAssistant.setOpenaiCreatedAt(Long.valueOf((Integer) responseMap.get("created_at")));
                this.saveOpenAiAsset(openAiAssistant);
            } else {
                logger.error("Error at creating or updating Assistant with OpenAi. Http Response Code="+response.code() +" Error description:" + response.body().string() );
                return false;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    private void createOpenaiVectorStore(OpenAiAssistant openAiAssistant) {
        if (openAiAssistant.getOpenaiFileIds() == null || openAiAssistant.getOpenaiFileIds().isEmpty()) {
            return;
        }

        String openAiAssistantUrl = "https://api.openai.com/v1/vector_stores";
        String requestUrl = openAiAssistantUrl;

        Map<String, Object> parametersMap = new HashMap<>();
        parametersMap.put("name", "vector_store_for_assistant_" + openAiAssistant.getId());
        parametersMap.put("file_ids", openAiAssistant.getOpenaiFileIds());

        String jsonString = null;
        try {
            jsonString = objectMapper.writeValueAsString(parametersMap);
        } catch (JsonProcessingException e) {
            logger.error("Error at Creating the vector store for the ChatbotAssistant. Assistant ID: " + openAiAssistant.getId(), e.getMessage());
        }

        RequestBody requestBody = RequestBody.create(
                MediaType.parse("application/json; charset=utf-8"),
                jsonString
        );

        Request request = new Request.Builder()
                .url(requestUrl)
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " +openAiAssistant.getChatbot().getOpenAiApiKey())
                .addHeader("OpenAI-Beta", "assistants=v2")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (response.code() == 200) {
                // Get response body
                String responseBody = response.body().string();
                Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
                openAiAssistant.setOpenaiVectorStoreId((String) responseMap.get("id"));
                openAiAssistant.setOpenaiCreatedAt(Long.valueOf((Integer) responseMap.get("created_at")));
                this.saveOpenAiAssetVectorStore( openAiAssistant.getOpenaiVectorStoreId(), openAiAssistant.getChatbot());
            } else {
                logger.error("Error at creating Vector Store ID. Http Response Code="+response.code(), response.body().string() );
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private void saveOpenAiAsset (OpenAiAssistant assistant) {
        OpenAiAsset asset = openAiAssetRepository.findById(assistant.getId()).orElse(null);
        if (asset == null)
            asset = new OpenAiAsset();
        asset.setChatbot(assistant.getChatbot());
        asset.setOpenAiAssetType(OpenAiAssetType.ASSISTANT);
        asset.setOpenaiId(assistant.getOpenaiId());
        openAiAssetRepository.save(asset);
    }

    private void saveOpenAiAsset (ChatbotKnowledge knowledge) {
        OpenAiAsset asset = openAiAssetRepository.findById(knowledge.getOpenaiFileId()).orElse(null);
        if (asset == null)
            asset = new OpenAiAsset();
        asset.setOpenAiAssetType(OpenAiAssetType.FILE);
        asset.setOpenaiId(knowledge.getOpenaiFileId());
        asset.setChatbot(knowledge.getChatbot());
        openAiAssetRepository.save(asset);
    }

    private void saveOpenAiAssetVectorStore(String vectorStoreId, Chatbot chatbot) {
        OpenAiAsset asset = openAiAssetRepository.findById(vectorStoreId).orElse(null);
        if (asset == null)
            asset = new OpenAiAsset();
        asset.setOpenAiAssetType(OpenAiAssetType.VECTOR_STORE);
        asset.setOpenaiId(vectorStoreId);
        asset.setChatbot(chatbot);
        openAiAssetRepository.save(asset);
    }

}
