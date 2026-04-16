package edu.utah.uauthorbot.services.llm;

import dev.langchain4j.classification.ClassificationResult;
import dev.langchain4j.classification.EmbeddingModelTextClassifier;
import dev.langchain4j.classification.ScoredLabel;
import dev.langchain4j.classification.TextClassifier;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.chat.request.ResponseFormatType;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonSchema;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.filter.Filter;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import edu.utah.uauthorbot.config.ApplicationContextProvider;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.DataSlot;
import edu.utah.uauthorbot.model.LlmResponse;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.EntityDetectionRequestDescriptor;
import edu.utah.uauthorbot.model.descriptors.LLMModelConfigDescriptor;
import edu.utah.uauthorbot.model.entities.*;
import edu.utah.uauthorbot.model.enums.ContentSearchType;
import edu.utah.uauthorbot.model.enums.KnowledgeType;
import edu.utah.uauthorbot.repository.AiAssistantRepository;
import edu.utah.uauthorbot.repository.ChatbotKnowledgeRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import edu.utah.uauthorbot.services.LLMModelConfigMergeService;
import edu.utah.uauthorbot.services.LiveKnowledgeInstanceService;
import edu.utah.uauthorbot.services.Serialization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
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
    private final ChatbotKnowledgeRepository chatbotKnowledgeRepository;
    private final Serialization serialization;
    private final ChatbotRepository chatbotRepository;
    private final LiveKnowledgeInstanceService liveKnowledgeInstanceService;
    private final ChatbotSessionRepository chatbotSessionRepository;
    private final LLMModelConfigMergeService lLMModelConfigMergeService;

    @Value("${uauthorbot.llmserver.ollama.entity-detection-default-model}")
    private String entityDetectionDefaultModel; // default model for entity detection
    @Value("${uauthorbot.llmserver.chat-timeout:60}")
    private Long chatTimeoutSeconds;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public LlmConversationService(
            EmbeddingModel embeddingModel,
            EmbeddingStore embeddingStore,
            PersistentChatMemoryStoreService chatMemoryStoreService,
            AiAssistantRepository aiAssistantRepository,
            ChatbotKnowledgeRepository chatbotKnowledgeRepository,
            Serialization serialization, ChatbotRepository chatbotRepository, LiveKnowledgeInstanceService liveKnowledgeInstanceService, ChatbotSessionRepository chatbotSessionRepository, LLMModelConfigMergeService lLMModelConfigMergeService) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.chatMemoryStoreService = chatMemoryStoreService;
        this.aiAssistantRepository = aiAssistantRepository;
        this.chatbotKnowledgeRepository = chatbotKnowledgeRepository;


        this.serialization = serialization;
        this.chatbotRepository = chatbotRepository;
        this.liveKnowledgeInstanceService = liveKnowledgeInstanceService;
        this.chatbotSessionRepository = chatbotSessionRepository;
        this.lLMModelConfigMergeService = lLMModelConfigMergeService;
    }


    public LlmResponse runAssistant(String assistantId, ChatbotDescriptor chatbotDescriptor, String question, String additionalInstructions, ChatbotSession chatbotSession, boolean useConversationHistoryForContext) throws ChatbotException
    {
        AiAssistant aiAssistant = aiAssistantRepository.findById(assistantId).orElse(null);


        String instructions = aiAssistant.getInstructions();
        if (additionalInstructions != null && !additionalInstructions.isEmpty())
            instructions = instructions + "\n\n"+ additionalInstructions;

        Chatbot chatbot = chatbotRepository.findById(chatbotDescriptor.getId()).get();

        Map<String, LLMModelConfigDescriptor> combinedLLMConfigs = lLMModelConfigMergeService.getMergedLLMModelConfigs(chatbot.getId(),true);
        LLMModelConfigDescriptor llmModelConfigDescriptor = combinedLLMConfigs.get(aiAssistant.getLlmModelConfigName());


        List<ChatbotKnowledge> staticKnowledgeList = new ArrayList<>();
        List<ChatbotKnowledge> liveKnowledgeList = new ArrayList<>();

        aiAssistant.getKnowledgeReferenceIds().forEach(id -> {
            chatbotKnowledgeRepository.findByReferenceIdAndChatbot(id, chatbot).ifPresent(chatbotKnowledge -> {
                if (chatbotKnowledge.getKnowledgeType() == KnowledgeType.LIVEDATA) {
                    liveKnowledgeList.add(chatbotKnowledge);
                } else {
                    staticKnowledgeList.add(chatbotKnowledge);
                }
            });
        });

        List<String> staticKnowledgeIdList = staticKnowledgeList.stream().map(ChatbotKnowledge::getId).collect(Collectors.toList());
        List<String> liveKnowledgeIdList = liveKnowledgeList.stream().map(ChatbotKnowledge::getId).collect(Collectors.toList());
        List<String> documentSessionHx = new ArrayList<>();

        if (useConversationHistoryForContext) {
            documentSessionHx.add(chatbotSession.getId());
            documentSessionHx.addAll(chatbotSession.getPreviousSessionIds() );
        }

        return runTheAssistant( assistantId, staticKnowledgeIdList, liveKnowledgeIdList,//aiAssistant.getKnowledgeReferenceIds(),
                llmModelConfigDescriptor,
                question,
                instructions,
                chatbotSession.getId(),
                aiAssistant.getParameters().getTemperature(),
                aiAssistant.getParameters().getTopP(),
                aiAssistant.getParameters().getMaxMessagesHx(),
                documentSessionHx);
    }

    private boolean shouldUseSemantic (ChatbotKnowledge chatbotKnowledge) {
        return chatbotKnowledge.getContentSearchType() != ContentSearchType.SEMANTIC || chatbotKnowledge.getContentSearchType() == ContentSearchType.HYBRID;
    }

    private boolean shouldUseTextSearch (ChatbotKnowledge chatbotKnowledge) {
        return chatbotKnowledge.getContentSearchType() != ContentSearchType.TEXT || chatbotKnowledge.getContentSearchType() == ContentSearchType.HYBRID;
    }

    private Document buildDocumentFromChatbotSession(String chatbotSessionId) {
        ChatbotSession chatbotSession = chatbotSessionRepository.findById(chatbotSessionId).orElse(null);
        return buildDocumentFromChatbotSession(chatbotSession);
    }

    private Document buildDocumentFromChatbotSession(ChatbotSession chatbotSession) {
        if (chatbotSession == null) return null;

        Metadata metadata = new Metadata();
        metadata.put("chatbot_session_id", chatbotSession.getId());
        metadata.put("chatbot_session_create_datetime", chatbotSession.getCreateTs().toString());
        if (chatbotSession.getStartTs() != null) {
            metadata.put("chatbot_session_start_datetime", chatbotSession.getStartTs().toString());
        }
        metadata.put("chatbot_session_status", chatbotSession.getStatus().name());
        if (chatbotSession.getProfile() != null && !chatbotSession.getProfile().isEmpty()) {
            metadata.put("profile", chatbotSession.getProfile());
        }
        if (chatbotSession.getChatbotDisplayName() != null && !chatbotSession.getChatbotDisplayName().isEmpty()) {
            metadata.put("chatbot_bot_name", chatbotSession.getChatbotDisplayName());
        }
        if (chatbotSession.getUserDisplayName() != null && !chatbotSession.getUserDisplayName().isEmpty()) {
            metadata.put("chatbot_user_name", chatbotSession.getUserDisplayName());
        }
        if (chatbotSession.getLastInteractionTs() != null) {
            metadata.put("last_last_interaction_datetime", chatbotSession.getLastInteractionTs().toString());
        }

        Map<String, Object> documentContent = new HashMap<>();
        documentContent.put("transcript", chatbotSession.getTranscript());
        documentContent.put("data", chatbotSession.getDataSlots());

        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        String conversationTranscript = serialization.serializePojo(documentContent);
        Document document = Document.from(conversationTranscript, metadata);
        return document;
    }

    public LlmResponse runTheAssistant(String assistantId, List<String> staticKnowledgeIdList, List<String> liveKnowledgeIdList, LLMModelConfigDescriptor llmModelConfig, String question, String instructions, String chatbotSessionId, Double temperature, Double topP, int historyMaxMessages, List<String> documentSessionsHx) {
        ChatModel chatModel = buildChatModel(llmModelConfig, temperature, topP);
        Filter filter = null;
        Instant start = Instant.now();
        LlmResponse llmResponse = new LlmResponse();

        List<Document> textSearchDocumentList = new ArrayList<>();

        //add History.
        if (documentSessionsHx != null && documentSessionsHx.size() > 0) {
            for (String contextDocumentSessionId : documentSessionsHx) {
                Document document = buildDocumentFromChatbotSession(contextDocumentSessionId);
                if (document != null) {
                    textSearchDocumentList.add(document);
                }
            }
        }


        filter = metadataKey("chatbot_knowledge_id").isEqualTo("0000000"); //this is just to add a filter that won't match any content in repository to represent no knowledge is being used.
        for (String liveChatbotKnowlegeId : liveKnowledgeIdList) {
            LiveKnowledgeInstance liveKnowledgeInstance = liveKnowledgeInstanceService.retrieveOrCreateLiveKnowledgeIfNeeded(liveChatbotKnowlegeId, chatbotSessionId);
            if (liveKnowledgeInstance!= null && shouldUseSemantic(liveKnowledgeInstance.getChatbotKnowledge())) {
                filter = filter.or(metadataKey("live_knowledge_instance_id").isEqualTo(liveKnowledgeInstance.getId()));
            }

            if (liveKnowledgeInstance!= null && shouldUseTextSearch(liveKnowledgeInstance.getChatbotKnowledge())) {
                Document document = Document.from(liveKnowledgeInstance.getChatbotKnowledge().getKnowledgeText());
                decorateDocumentWithKnowledge(document, liveKnowledgeInstance.getChatbotKnowledge());
                textSearchDocumentList.add(document);
            }
        };


        if (staticKnowledgeIdList != null && staticKnowledgeIdList.size() > 0) {
            for (int i = 0; i < staticKnowledgeIdList.size(); i++) {
                String knowledgeId = staticKnowledgeIdList.get(i);
                ChatbotKnowledge chatbotKnowledge = chatbotKnowledgeRepository.findById(knowledgeId).orElse(null);
                if (chatbotKnowledge == null) continue;

                if (shouldUseSemantic(chatbotKnowledge)) {
                    filter = filter.or(metadataKey("chatbot_knowledge_id").isEqualTo(knowledgeId));
                }

                if (shouldUseTextSearch(chatbotKnowledge)) {
                    Document document = Document.from(chatbotKnowledge.getKnowledgeText());
                    decorateDocumentWithKnowledge(document, chatbotKnowledge);
                    textSearchDocumentList.add(document);
                }
            }
        }


        /********BEGIN: NO VECTOR EMBEDDING***********/
        InMemoryEmbeddingStore<TextSegment> inMemoryEmbeddingStore = new InMemoryEmbeddingStore<>();
        EmbeddingStoreIngestor embeddingStoreIngestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(1000, 200)) // Chunks of 1000 chars
                .embeddingStore(inMemoryEmbeddingStore)
                .embeddingModel(new AllMiniLmL6V2EmbeddingModel()) // Runs locally
                .build();

        if (textSearchDocumentList.size() > 0) {
            embeddingStoreIngestor.ingest(textSearchDocumentList);
        }


        EmbeddingStoreContentRetriever.EmbeddingStoreContentRetrieverBuilder embeddingStoreContentRetrieverInMemoryBuilder = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(inMemoryEmbeddingStore)
                .embeddingModel(new AllMiniLmL6V2EmbeddingModel())
                .maxResults(3);
        /********END: NO VECTOR EMBEDDING***********/


        /********BEGIN: VECTOR EMBEDDING***********/
        EmbeddingStoreContentRetriever.EmbeddingStoreContentRetrieverBuilder embeddingStoreContentRetrieverBuilder = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .filter(filter)
                .embeddingModel(embeddingModel)
                .maxResults(3);
        /********END: VECTOR EMBEDDING***********/


        EmbeddingStoreContentRetriever embeddingStoreContentRetriever =
                embeddingStoreContentRetrieverBuilder.build();
        EmbeddingStoreContentRetriever embeddingStoreContentRetrieverInMemory =
                embeddingStoreContentRetrieverInMemoryBuilder.build();

        ContentRetriever compositeRetriever = query -> {
            List<Content> results = new ArrayList<>();
            results.addAll(embeddingStoreContentRetriever.retrieve(query));
            results.addAll(embeddingStoreContentRetrieverInMemory.retrieve(query));
            return results;
        };

        ChatMemoryProvider chatMemoryProvider = memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(historyMaxMessages)
                .chatMemoryStore(chatMemoryStoreService)
                .build();

        Assistant assistant;
        embeddingStoreContentRetrieverBuilder.filter(filter);
        assistant = AiServices.builder(Assistant.class)
                .systemMessageProvider(chatMemoryId -> instructions)
                .chatMemoryProvider(chatMemoryProvider)
                .chatModel(chatModel)
                .contentRetriever(compositeRetriever)
                .build();

        Response<String> responseAnswer;
        String answer = "";
        try {
            responseAnswer = assistant.chat(chatbotSessionId, question);
            Object objectContent = responseAnswer.content();
            AiMessage aiMessage = (AiMessage)objectContent;
            answer = aiMessage.text();
            llmResponse.setAssistantId(assistantId);
            llmResponse.setResponse(answer.replaceAll("(?s)<think>.*?</think>", "").trim());
            llmResponse.setModelName(llmModelConfig.getModelName());
            llmResponse.setInputTokenCount( responseAnswer.tokenUsage().inputTokenCount() );
            llmResponse.setOutputTokenCount(responseAnswer.tokenUsage().outputTokenCount() );

        } catch (Exception e) {
            answer = "Error running the assistant. \nError message: " +  e.getMessage();
            llmResponse.setAssistantId(assistantId);
            llmResponse.setResponse(answer);
            llmResponse.setError(answer);
            logger.error("Error running the assistant.", e);
        }
        Instant end = Instant.now();
        Instant duration = end.minusMillis(start.toEpochMilli());
        llmResponse.setResponseTimeMs(duration.toEpochMilli());

        return llmResponse;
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

    private void decorateDocumentWithKnowledge(Document document, ChatbotKnowledge chatbotKnowledge) {
        document.metadata().put("knowledge_id", chatbotKnowledge.getId());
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


    private ChatModel buildChatModel(LLMModelConfigDescriptor llmModelConfigDescriptor, Double temperature, Double topP) {
        switch (llmModelConfigDescriptor.getProvider()) {
            case OPENAI -> {
                return OpenAiChatModel.builder()
                        .apiKey(llmModelConfigDescriptor.getApiKey())
                        .baseUrl(llmModelConfigDescriptor.getBaseUrl())
                        .modelName(llmModelConfigDescriptor.getModelName())
//                    .temperature(temperature)
                        .topP(topP)
                        .logRequests(false)
                        .logResponses(false)
                        .maxRetries(0)
                        .returnThinking(false)
                        .timeout(Duration.ofSeconds(chatTimeoutSeconds))
                        .build();
            }

            case OLLAMA -> {
                return OllamaChatModel.builder()
                        .baseUrl(llmModelConfigDescriptor.getBaseUrl())
                        .modelName(llmModelConfigDescriptor.getModelName())
                        .temperature(temperature)
                        .topP(topP)
                        .maxRetries(0)
                        .logRequests(false)
                        .returnThinking(false)
                        .logResponses(false)
                        .timeout(Duration.ofSeconds(chatTimeoutSeconds))
                        .build();
            }
            default -> throw new IllegalArgumentException("Unknown provider: " + llmModelConfigDescriptor.getProvider());
        }
    }

    public Map<String, Object> detectDataFromString(EntityDetectionRequestDescriptor descriptor, ChatbotDescriptor chatbotDescriptor) {
        Map<String, Object> returnData = new HashMap<>();
        if (descriptor.getDataDictionary() == null || descriptor.getDataDictionary().isEmpty() || descriptor.getText() == null || descriptor.getText().isEmpty()) {
            return returnData;
        }

        //apply defaults if needed

        String llmConfigName = descriptor.getLlmConfigName() == null || descriptor.getLlmConfigName().isEmpty() ? entityDetectionDefaultModel : descriptor.getLlmConfigName();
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

            LLMModelConfigDescriptor llmModelConfigDescriptor = lLMModelConfigMergeService.getMergedLLMModelConfigs(chatbotDescriptor.getId(),true).get(llmConfigName);

            ChatModel chatModel = buildChatModel(llmModelConfigDescriptor, temperature, topP);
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
    Response<String> chat(@MemoryId String memoryId, @UserMessage String userMessage);
}
