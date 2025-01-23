package edu.utah.uauthorbot.services.llm;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.Filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

import static dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey;

@Service
public class LlmConversationService {
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore embeddingStore;
    private final PersistentChatMemoryStoreService chatMemoryStoreService;

    @Value("${uauthorbot.llmserver.ollama.embed-text-model}")
    private String embedTextModel; // Embed text model
    @Value("${uauthorbot.llmserver.ollama.url}")
    private String ollamaServerBaseURL;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public LlmConversationService(EmbeddingModel embeddingModel, EmbeddingStore embeddingStore, PersistentChatMemoryStoreService chatMemoryStoreService) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.chatMemoryStoreService = chatMemoryStoreService;
    }

    public String questionTheContent(List<String> knowledgeIds, String modelName, String question, String instructions, String chatbotSessionId, String openAiApiKey) {
//        String question = "please summarize the content of the text about the blue vw van for me.";
//
//        Embedding queryEmbedding = embeddingModel.embed(question).content();
//
//        Filter filter = metadataKey("chatbot_knowledge_id").isEqualTo(knowledgeId);
//        EmbeddingSearchRequest embeddingSearchRequest1 = EmbeddingSearchRequest.builder()
//                .queryEmbedding(queryEmbedding)
//                .filter(filter)
//                .build();
//
//        EmbeddingSearchResult<TextSegment> embeddingSearchResult1 = embeddingStore.search(embeddingSearchRequest1);
//        EmbeddingMatch<TextSegment> embeddingMatch1 = embeddingSearchResult1.matches().get(0);
//        System.out.println(embeddingMatch1.embedded().text());
//
//        return "";


//        String question = "Today is Jan 16 2025. What is the sky condition for today in utah?";
        ChatLanguageModel chatLanguageModel = null;
        if (modelName.toLowerCase().contains("gpt")) {
            chatLanguageModel = buildOpenAiChatLanguageModel(modelName, openAiApiKey);
        } else {
            chatLanguageModel = buildChatLanguageModel(modelName);
        }

        Filter filter = null;

        if (knowledgeIds != null && knowledgeIds.size() > 0) {
            for (int i = 0; i < knowledgeIds.size(); i++) {
                String knowledgeId = knowledgeIds.get(i);
                if (i == 0) {
                    filter = metadataKey("chatbot_knowledge_reference_id").isEqualTo(knowledgeId);
                } else {
                    filter = filter.or(metadataKey("chatbot_knowledge_reference_id").isEqualTo(knowledgeId));
                }
            }
        }

//        Filter filter = metadataKey("chatbot_knowledge_reference_id").isEqualTo(knowledgeIds.get(0));
//
//
//        filter = filter.or(metadataKey("chatbot_knowledge_reference_id").isEqualTo(knowledgeIds.get(1)) );
        EmbeddingStoreContentRetriever.EmbeddingStoreContentRetrieverBuilder embeddingStoreContentRetrieverBuilder = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(3);

        if (filter != null) {
            embeddingStoreContentRetrieverBuilder.filter(filter);
        }

        EmbeddingStoreContentRetriever embeddingStoreContentRetriever =
                embeddingStoreContentRetrieverBuilder.build();

        ChatMemoryProvider chatMemoryProvider = memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(10)
                .chatMemoryStore(chatMemoryStoreService)
                .build();



        Assistant assistant = null;
        if (filter != null) {
            embeddingStoreContentRetrieverBuilder.filter(filter);
            assistant = AiServices.builder(Assistant.class)
                    .systemMessageProvider(chatMemoryId -> instructions)
                    .chatMemoryProvider(chatMemoryProvider)
                    .chatLanguageModel(chatLanguageModel)
                    .contentRetriever(embeddingStoreContentRetriever)
                    .build();
        } else {
            assistant = AiServices.builder(Assistant.class)
                    .systemMessageProvider(chatMemoryId -> instructions)
                    .chatMemoryProvider(chatMemoryProvider)
                    .chatLanguageModel(chatLanguageModel)
                    .build();
        }


//        InMemoryEmbeddingStore inMemoryEmbeddingStore = new InMemoryEmbeddingStore();
//        inMemoryEmbeddingStore.
        String answer = assistant.chat(chatbotSessionId, question);
        System.out.println("The answer is =======> : " + answer);
        return answer;
    }

    private ChatLanguageModel buildChatLanguageModel(String modelName) {
        return OllamaChatModel.builder()
                .baseUrl(ollamaServerBaseURL)
                .modelName(modelName)
                .temperature(0.5)
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    private ChatLanguageModel buildOpenAiChatLanguageModel(String modelName, String openAiApiKey) {
        return OpenAiChatModel.builder()
                .apiKey(openAiApiKey)
                .modelName(modelName)
                .temperature(0.5)
                .logRequests(true)
                .logResponses(true)
                .build();
    }

}

interface Assistant {
    String chat(@MemoryId String memoryId, @UserMessage String userMessage);
}
