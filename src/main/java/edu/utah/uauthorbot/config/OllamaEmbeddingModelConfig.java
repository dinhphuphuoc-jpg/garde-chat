package edu.utah.uauthorbot.config;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class OllamaEmbeddingModelConfig {

    @Value("${uauthorbot.llmserver.ollama.embed-text-model}")
    private String embedTextModel; // Embed text model
    @Value("${uauthorbot.llmserver.ollama.url}")
    private String ollamaServerBaseURL;


    @Bean
    EmbeddingModel ollamaEmbeddingModel() {
        return OllamaEmbeddingModel.builder()
                .baseUrl(ollamaServerBaseURL)
                .modelName(embedTextModel)
//                .modelName("llama3.2")
                .logRequests(true)
                .logResponses(true)
                .build();
    }
}
