package edu.utah.uauthorbot.services.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.classification.ClassificationResult;
import dev.langchain4j.classification.EmbeddingModelTextClassifier;
import dev.langchain4j.classification.ScoredLabel;
import dev.langchain4j.classification.TextClassifier;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.chat.request.ResponseFormatType;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonSchema;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.Filter;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.DataSlot;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.EntityDetectionRequestDescriptor;
import edu.utah.uauthorbot.model.entities.AiAssistant;
import edu.utah.uauthorbot.repository.AiAssistantRepository;
import edu.utah.uauthorbot.services.Serialization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey;

@Service
public class LlmConversationService {
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore embeddingStore;
    private final PersistentChatMemoryStoreService chatMemoryStoreService;
    private final AiAssistantRepository aiAssistantRepository;
    private final Serialization serialization;

    @Value("${uauthorbot.llmserver.ollama.entity-detection-default-model}")
    private String entityDetectionDefaultModel; // default model for entity detection
    @Value("${uauthorbot.llmserver.ollama.url}")
    private String ollamaServerBaseURL;
    @Value("${uauthorbot.llmserver.chat-timeout:60}")
    private Long chatTimeoutSeconds;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public LlmConversationService(EmbeddingModel embeddingModel, EmbeddingStore embeddingStore, PersistentChatMemoryStoreService chatMemoryStoreService, AiAssistantRepository aiAssistantRepository, Serialization serialization) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.chatMemoryStoreService = chatMemoryStoreService;
        this.aiAssistantRepository = aiAssistantRepository;
        this.serialization = serialization;
    }


    public String runAssistant(String assistantId, ChatbotDescriptor chatbotDescriptor, String question, String additionalInstructions, String chatbotSessionId) throws ChatbotException
    {
        AiAssistant aiAssistant = aiAssistantRepository.findById(assistantId).orElse(null);


        String instructions = aiAssistant.getInstructions();
        if (additionalInstructions != null && !additionalInstructions.isEmpty())
            instructions = instructions + "\n\n"+ additionalInstructions;

        return runTheAssistant(aiAssistant.getKnowledgeReferenceIds(),
                aiAssistant.getLlmModel(),
                question,
                instructions,
                chatbotSessionId,
                chatbotDescriptor.getOpenAiApiKey(),
                aiAssistant.getParameters().getTemperature(),
                aiAssistant.getParameters().getTopP(),
                aiAssistant.getParameters().getMaxMessagesHx() );
    }


    public String runTheAssistant(List<String> knowledgeIds, String modelName, String question, String instructions, String chatbotSessionId, String openAiApiKey, Double temperature, Double topP, int historyMaxMessages) {
        ChatLanguageModel chatLanguageModel =  buildChatLanguageModel(modelName, openAiApiKey, temperature, topP);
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
                .maxMessages(historyMaxMessages)
                .chatMemoryStore(chatMemoryStoreService)
                .build();

        Assistant assistant;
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

        String answer = "";
        try {
            answer = assistant.chat(chatbotSessionId, question);
        } catch (Exception e) {
            answer = "Error running the assistant. Assisant timeout is set to " +chatTimeoutSeconds+ " seconds. \nError message: " +  e.getMessage();
            logger.error("Error running the assistant.", e);
        }
        //System.out.println("answer: " + answer);
        return answer.replaceAll("(?s)<think>.*?</think>", "").trim();
    }

    public String classifyUserTextInput(String usertext, Map<String, List<String>> valueMatchingList) {
        TextClassifier<String> classifier = new EmbeddingModelTextClassifier<>(embeddingModel, valueMatchingList);

        ClassificationResult<String> classificationResult = classifier.classifyWithScores(usertext);

        ScoredLabel<String> highestScored = findHighestScoredLabel( classificationResult.scoredLabels() );

        if (highestScored == null) {
            return null;
        }

        if (highestScored.score() < 0.8) {
            return null;
        }
        return highestScored.label();
    }

    public Map<String, Object> classifyAndScoreUserTextInput(String usertext, Map<String, List<String>> valueMatchingList) {
        TextClassifier<String> classifier = new EmbeddingModelTextClassifier<>(embeddingModel, valueMatchingList);
        ClassificationResult<String> classificationResult = classifier.classifyWithScores(usertext);

        ScoredLabel<String> highestScored = findHighestScoredLabel( classificationResult.scoredLabels() );

        if (highestScored == null) {
            return null;
        }

        Map<String, Object> returnMap = new HashMap<>();
        returnMap.put("label", highestScored.label());
        returnMap.put("score", highestScored.score());
        return returnMap;
    }


    private ScoredLabel findHighestScoredLabel(List<ScoredLabel<String> > scoredLabels) {
        ScoredLabel highestScored = null;
        for (ScoredLabel<String> scoredLabel : scoredLabels) {
            if (highestScored == null || highestScored.score() < scoredLabel.score()) {
                highestScored = scoredLabel;
            }
        }
        return highestScored;
    }


    private ChatLanguageModel buildChatLanguageModel(String modelName, String openAiApiKey, Double temperature, Double topP) {
        if (modelName.toLowerCase().startsWith("openai-")) {
            String openAiModelName = modelName.substring(7);
            return OpenAiChatModel.builder()
                    .apiKey(openAiApiKey)
                    .modelName(openAiModelName)
                    .temperature(temperature)
                    .topP(topP)
                    .logRequests(false)
                    .logResponses(false)
                    .timeout(Duration.ofSeconds(chatTimeoutSeconds))
                    .build();
        } else {
            return OllamaChatModel.builder()
                    .baseUrl(ollamaServerBaseURL)
                    .modelName(modelName)
                    .temperature(temperature)
                    .topP(topP)
                    .logRequests(false)
                    .logResponses(false)
                    .timeout(Duration.ofSeconds(chatTimeoutSeconds))
                    .build();
        }
    }

    public Map<String, Object> detectDataFromString(EntityDetectionRequestDescriptor descriptor, ChatbotDescriptor chatbotDescriptor) {
        Map<String, Object> returnData = new HashMap<>();
        if (descriptor.getDataDictionary() == null || descriptor.getDataDictionary().isEmpty() || descriptor.getText() == null || descriptor.getText().isEmpty()) {
            return returnData;
        }

        //apply defaults if needed
        String modelName = descriptor.getModel() == null || descriptor.getModel().isEmpty() ? entityDetectionDefaultModel : descriptor.getModel();
        Double temperature = descriptor.getTemperature() == null ? 0.2 : descriptor.getTemperature();
        Double topP = descriptor.getTopP() == null ? 0.2 : descriptor.getTopP();

        try {
            List<String> requiredList = descriptor.getDataDictionary().stream().map(DataSlot::getName).collect(Collectors.toList());
            JsonObjectSchema.Builder jsonObjectSchemaBuilder = JsonObjectSchema.builder();
            for (DataSlot dataSlot : descriptor.getDataDictionary()) {
                switch (dataSlot.getDataType()) {
                    case BOOLEAN -> jsonObjectSchemaBuilder.addBooleanProperty(dataSlot.getName(), dataSlot.getDescription());
                    case NUMERIC -> jsonObjectSchemaBuilder.addNumberProperty(dataSlot.getName(), dataSlot.getDescription());
                    case TEXT -> jsonObjectSchemaBuilder.addStringProperty(dataSlot.getName(), dataSlot.getDescription());
                }
            }

            ResponseFormat responseFormat = ResponseFormat.builder()
                    .type(ResponseFormatType.JSON) // type can be either TEXT (default) or JSON
                    .jsonSchema(JsonSchema.builder()
                            .name("Data") // OpenAI requires specifying the name for the schema
                            .rootElement(
                                    jsonObjectSchemaBuilder
                                            .required(requiredList)
                                            .build()
                            )
                            .build())
                    .build();


            dev.langchain4j.data.message.UserMessage userMessage = dev.langchain4j.data.message.UserMessage.from( descriptor.getText() ) ;

            ChatRequest chatRequest = ChatRequest.builder()
                    .responseFormat(responseFormat)
                    .messages(userMessage)
                    .build();
            ChatLanguageModel chatModel = buildChatLanguageModel(modelName, chatbotDescriptor.getOpenAiApiKey(), temperature, topP);
            ChatResponse chatResponse = chatModel.chat(chatRequest);
            String output = chatResponse.aiMessage().text();
            returnData = this.serialization.deserializeFromJson(output, Map.class);

        } catch (Exception e) {
            logger.error("Error running the detection.", e);
        }
        return returnData;
    }

}

interface Assistant {
    String chat(@MemoryId String memoryId, @UserMessage String userMessage);
}
