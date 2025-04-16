package edu.utah.uauthorbot.config;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.HttpURLConnection;
import java.net.URL;


@Configuration
public class OllamaEmbeddingModelConfig {

    @Value("${uauthorbot.llmserver.ollama.embed-text-model}")
    private String embedTextModel; // Embed text model
    @Value("${uauthorbot.llmserver.ollama.url}")
    private String ollamaServerBaseURL;


    @Bean
    EmbeddingModel ollamaEmbeddingModel() {
        if (isOllamaServerAvailable(ollamaServerBaseURL)) {
            return OllamaEmbeddingModel.builder()
                    .baseUrl(ollamaServerBaseURL)
                    .modelName(embedTextModel)
//                .modelName("llama3.2")
                    .logRequests(false)
                    .logResponses(false)
                    .build();
        } else {
            return null;
        }

    }

    /**
     * Checks if the Ollama server is reachable.
     *
     * @param serverUrl The base URL of the Ollama server.
     * @return true if the server is reachable; false otherwise.
     */
    private boolean isOllamaServerAvailable(String serverUrl) {
        try {
            URL url = new URL(serverUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(2000); // 2 seconds timeout
            connection.setReadTimeout(2000);
            return (connection.getResponseCode() == HttpURLConnection.HTTP_OK);
        } catch (Exception e) {
            return false; // Server unavailable
        }
    }

}
