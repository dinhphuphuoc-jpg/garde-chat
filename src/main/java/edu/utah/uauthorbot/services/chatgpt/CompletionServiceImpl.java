package edu.utah.uauthorbot.services.chatgpt;

import edu.utah.uauthorbot.model.openai.chatgpt.*;
import edu.utah.uauthorbot.services.Serialization;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CompletionServiceImpl implements CompletionService{

    @Autowired
    OkHttpClient client;
    @Autowired
    Serialization serialization;

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public ChatCompletionChunk postCompletion(ChatCompletionRequest chatCompletionRequest, String apiKey) throws Exception {

        // Build the FormBody object
        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");

        RequestBody requestBody = RequestBody.create( serialization.serializeChatGptCompletion(chatCompletionRequest), mediaType);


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

        RequestBody requestBody = RequestBody.create(serialization.serializeChatGptCompletionLegacy(chatGptCompletionLegacy), mediaType);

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

}
