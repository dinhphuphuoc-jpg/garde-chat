package edu.utah.uauthorbot.services.langchainserver;

import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;
import edu.utah.uauthorbot.model.openai.langchain.LocalCompletionResponse;
import edu.utah.uauthorbot.services.Serialization;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class LangchainServerServiceImpl implements LangchainServerService {

    @Autowired
    OkHttpClient client;
    @Autowired
    Serialization serialization;
    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public String postCompletion(ChatCompletionRequest chatCompletionRequest, String localKnowledgeName, boolean restrictToLocalKnowledge, String apiKey, Long chatbotId) throws Exception {
        // Build the FormBody object
        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");

        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("completionRequest", chatCompletionRequest);
        requestMap.put("databaseName", chatbotId + "_" +localKnowledgeName);
        requestMap.put("restrictToLocalKnowledge", restrictToLocalKnowledge);
        requestMap.put("chatgptApiKey", apiKey);


        RequestBody requestBody = RequestBody.create( serialization.serializePojo(requestMap), mediaType);

        // Create a POST request to the OpenAI API for file upload
        Request request = new Request.Builder()
                .url("http://localhost:5000/completion")
//                .addHeader("Authorization", "Bearer " + apiKey)
                .post(requestBody)
                .build();
        try {

            // Execute the request and handle the response
            Call call = client.newCall(request);
            Response response = call.execute();
            String responseBody = response.body().string();
            LocalCompletionResponse localCompletionResponse = serialization.deserializeFromJson(responseBody, LocalCompletionResponse.class);
            return localCompletionResponse.getCompletionAnswer();
        } catch (Exception ex) {
            logger.error("Error calling the Local Langchain servers.", ex);
            return "Error with chatbot";
        }
    }


    @Override
    public String generateVectorizedChatbotKnowledge(ChatbotKnowledge chatbotKnowledge) throws Exception {
        // Build the FormBody object
        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
        Map<String, String> dataToBeTrained = new HashMap<>();

        dataToBeTrained.put("dataId", chatbotKnowledge.getChatbot().getId() + "_" +chatbotKnowledge.getName());
        dataToBeTrained.put("textData", chatbotKnowledge.getKnowledgeText());
        dataToBeTrained.put("chatgptApiKey", chatbotKnowledge.getChatbot().getOpenAiApiKey());

        RequestBody requestBody = RequestBody.create( serialization.serializePojo(dataToBeTrained), mediaType);

        // Create a POST request to the OpenAI API for file upload
        Request request = new Request.Builder()
                .url("http://localhost:5000/data")
//                .addHeader("Authorization", "Bearer " + apiKey)
                .post(requestBody)
                .build();
        try {

            // Execute the request and handle the response
            Call call = client.newCall(request);
            Response response = call.execute();
            String responseBody = response.body().string();
            LocalCompletionResponse localCompletionResponse = serialization.deserializeFromJson(responseBody, LocalCompletionResponse.class);
            return localCompletionResponse.getCompletionAnswer();
        } catch (Exception ex) {
            logger.error("Error vectorizing the data on Local Langchain servers.", ex);
            return "Error with chatbot training data";
        }
    }

}
