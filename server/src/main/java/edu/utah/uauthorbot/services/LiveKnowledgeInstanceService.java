package edu.utah.uauthorbot.services;


import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import edu.utah.uauthorbot.HtmlUtils;
import edu.utah.uauthorbot.model.ApiRequestInput;
import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.entities.LiveKnowledgeInstance;
import edu.utah.uauthorbot.model.enums.ContentSearchType;
import edu.utah.uauthorbot.model.enums.KnowledgeType;
import edu.utah.uauthorbot.repository.ChatbotKnowledgeRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import edu.utah.uauthorbot.repository.LiveKnowledgeInstanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of the ChatbotKnowledgeService interface that provides operations for managing chatbot knowledge.
 */
@Service
public class LiveKnowledgeInstanceService {

    private final ChatbotKnowledgeRepository chatbotKnowledgeRepository;
    private final LiveKnowledgeInstanceRepository liveKnowledgeInstanceRepository;
    private final HttpRequestService httpRequestService;
    private final DataSlotUtilsService dataSlotUtilsService;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore embeddingStore;
    private final ChatbotSessionRepository chatbotSessionRepository;

    @Value("${uauthorbot.llmserver.live-knowledge-max-size-mbytes:10}")
    private long liveKnowledgeMaxSizeMBytes;


    public LiveKnowledgeInstanceService(
            ChatbotKnowledgeRepository chatbotKnowledgeRepository,
            LiveKnowledgeInstanceRepository liveKnowledgeInstanceRepository,
            HttpRequestService httpRequestService,
            DataSlotUtilsService dataSlotUtilsService,
            EmbeddingModel embeddingModel,
            EmbeddingStore embeddingStore, ChatbotSessionRepository chatbotSessionRepository) {
        this.chatbotKnowledgeRepository = chatbotKnowledgeRepository;
        this.httpRequestService = httpRequestService;
        this.dataSlotUtilsService = dataSlotUtilsService;
        this.liveKnowledgeInstanceRepository = liveKnowledgeInstanceRepository;
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.chatbotSessionRepository = chatbotSessionRepository;
    }


    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    /**
     * Retrieves an existing live knowledge instance based on the specified knowledge and session
     * identifiers or creates a new instance if none exists. The method determines whether the
     * live knowledge instance is session-specific or shared and operates accordingly.
     *
     * @param chatbotKnowledgeId the unique identifier of the chatbot knowledge to retrieve or use for creation
     * @param chatbotSessionId the chatbot session id; used if the live knowledge instance is session-specific
     * @return the retrieved or newly created LiveKnowledgeInstance, or null if the specified knowledge is static or does not exist
     */
    public LiveKnowledgeInstance retrieveOrCreateLiveKnowledgeIfNeeded(String chatbotKnowledgeId, String chatbotSessionId) {
        boolean sessionSpecific = false;
        ChatbotKnowledge chatbotKnowledge = chatbotKnowledgeRepository.findById(chatbotKnowledgeId).orElse(null);
        ChatbotSession chatbotSession = chatbotSessionRepository.findById(chatbotSessionId).orElse(null);

        if (chatbotKnowledge == null || chatbotKnowledge.getKnowledgeType() == KnowledgeType.STATIC) return null;


        if (chatbotKnowledge.getLiveKnowledgeProperties().isSessionSpecific())
            sessionSpecific = true;

        LiveKnowledgeInstance liveKnowledgeInstance = sessionSpecific && chatbotSession != null && chatbotSessionId != null && !chatbotSession.getId().trim().isEmpty() && !chatbotSession.getId().trim().isBlank() ?
                this.retrievePreciseLiveKnowledge(chatbotKnowledge, chatbotSession.getId()) :
                this.retrievePreciseLiveKnowledge(chatbotKnowledge, null);

        if (liveKnowledgeInstance == null) {
            liveKnowledgeInstance = this.createLiveKnowledgeInstance(chatbotKnowledge, chatbotSession );
        }
        return liveKnowledgeInstance;
    }

    private LiveKnowledgeInstance createLiveKnowledgeInstance(ChatbotKnowledge chatbotKnowledge, ChatbotSession chatbotSession) {
        String chatbotSessionId = chatbotSession != null ? chatbotSession.getId() : null;
        LiveKnowledgeInstance liveKnowledgeInstance = new LiveKnowledgeInstance();
        liveKnowledgeInstance.setId(UUID.randomUUID().toString());
        liveKnowledgeInstance.setObsolete(false);
        liveKnowledgeInstance.setChatbotKnowledge(chatbotKnowledge);
        liveKnowledgeInstance.setChatbotSessionId(chatbotSessionId);
        liveKnowledgeInstance.setCreateTs(Instant.now().toEpochMilli());

        retrieveAndIngestAndEmbedLiveKnowledgeContent(liveKnowledgeInstance, chatbotSession);


        liveKnowledgeInstance = liveKnowledgeInstanceRepository.save(liveKnowledgeInstance);
        return liveKnowledgeInstance;
    }

    /***
     * This function gets the content and of the chatbot knowledge and generates embeddings following format
     * 1. Gets the content and generates splits in segments of paragraph sizes. we want no more than 512 tokens
     * per paragraph
     * 2. One embedding is generated per paragraph, and that embedding will contain metadata to identify the source of the
     * content, this ID is the ID of the knowledge content.
     * @param liveKnowledgeInstance
     */
    private void retrieveAndIngestAndEmbedLiveKnowledgeContent(LiveKnowledgeInstance liveKnowledgeInstance, ChatbotSession chatbotSession) {
        deleteEmbeddingsIfAny(liveKnowledgeInstance.getChatbotKnowledge());

        //here we need to call the function to retrieve the knowledge content.
        ApiRequestInput apiRequestInput = liveKnowledgeInstance.getChatbotKnowledge().getLiveKnowledgeProperties().getApiRequestInput();
        if (chatbotSession != null) {
            //apply dataslots on the apiRequestInput
            applyDataSlotsApiRequest(apiRequestInput, chatbotSession);
        }

        String requestResult = httpRequestService.executeRequest(apiRequestInput, liveKnowledgeMaxSizeMBytes);
        if (requestResult == null)
            return;
        requestResult = HtmlUtils.stripHtmlIfPresent(requestResult);

        if (liveKnowledgeInstance.getChatbotKnowledge().getContentSearchType() == ContentSearchType.HYBRID || liveKnowledgeInstance.getChatbotKnowledge().getContentSearchType() == ContentSearchType.SEMANTIC) {
            DocumentByParagraphSplitter splitter = new DocumentByParagraphSplitter(1024, 0);
            Metadata metadata = new Metadata();
            metadata.put("chatbot_knowledge_id", liveKnowledgeInstance.getChatbotKnowledge().getId());
            metadata.put("live_knowledge_instance_id", liveKnowledgeInstance.getId());
            if (chatbotSession != null) metadata.put("chatbot_session_id", chatbotSession.getId());
            metadata.put("chatbot_knowledge_reference_id", liveKnowledgeInstance.getChatbotKnowledge().getReferenceId());
            metadata.put("chatbot_id", liveKnowledgeInstance.getChatbotKnowledge().getChatbot().getId());
            metadata.put("embed_ts_ms", Instant.now().toEpochMilli());

            Document document = Document.from(requestResult, metadata);
            List<TextSegment> textSegments = splitter.split(document);
            List<String> embedIds = new ArrayList<>();

            for (TextSegment textSegment : textSegments) {
                Embedding embedding = embeddingModel.embed(textSegment).content();
                String embeddingId = embeddingStore.add(embedding, textSegment);
                embedIds.add(embeddingId);
            }
            liveKnowledgeInstance.setEmbeddingsIdList(String.join(",", embedIds));
        }
        liveKnowledgeInstance.setKnowledgeContentText(requestResult);
        logger.info("Stored content for live knowledge id: " + liveKnowledgeInstance.getId());
    }


    /**
     * Replaces placeholders in the URL, body, headers, and query parameters of the given API request input
     * with their corresponding values from the chatbot session's data slots.
     *
     * @param apiRequestInput The object containing API request details such as URL, body, headers, and query parameters.
     * @param chatbotSession The chatbot session used to retrieve slot values for placeholder replacement. If null, the method exits without modifying the API request input.
     */
    private void applyDataSlotsApiRequest(ApiRequestInput apiRequestInput, ChatbotSession chatbotSession) {
        if (chatbotSession == null) return;
        String url = dataSlotUtilsService.replaceStringWithSlotValue( apiRequestInput.getUrl(), chatbotSession );
        apiRequestInput.setUrl(url);
        String body = dataSlotUtilsService.replaceStringWithSlotValue( apiRequestInput.getBody(), chatbotSession );
        apiRequestInput.setBody(body);
        apiRequestInput.getHeaders().forEach(paramEntry -> {
            String paramValue = dataSlotUtilsService.replaceStringWithSlotValue( paramEntry.getValue(), chatbotSession );
            paramEntry.setValue(paramValue);
        });
        apiRequestInput.getQueryParams().forEach(paramEntry -> {
            String paramValue = dataSlotUtilsService.replaceStringWithSlotValue( paramEntry.getValue(), chatbotSession );
            paramEntry.setValue(paramValue);
        });
    }


    /**
     *  TODO: THIS METHOD IS DUPLICATED. WE NEED TO DRY IT UP.
     * @param chatbotKnowledge
     */
    private void deleteEmbeddingsIfAny(ChatbotKnowledge chatbotKnowledge) {
        if (chatbotKnowledge.getEmbeddingsIdList() != null && !chatbotKnowledge.getEmbeddingsIdList().isEmpty()) {
            List<String> embeddingIds = Arrays.asList(chatbotKnowledge.getEmbeddingsIdList().split(","));
            embeddingStore.removeAll(embeddingIds);
            logger.info("Deleted embeddings for knowledge id: " + chatbotKnowledge.getId());
        }
    }



    /**
     * Retrieves a precise live knowledge instance associated with the given chatbot knowledge and session ID.
     * This method ensures that only one unexpired, non-obsolete instance is returned, or null if none exists.
     * If multiple instances are found, they are marked obsolete, and null is returned.
     *
     * @param chatbotKnowledge the chatbot knowledge for which the live knowledge instance is to be retrieved
     * @param chatbotSessionId the session ID associated with the live knowledge instance, or null for a non-session-specific query
     * @return a {@code LiveKnowledgeInstance} if exactly one valid, unexpired instance exists; otherwise, {@code null}
     */
    private LiveKnowledgeInstance retrievePreciseLiveKnowledge(ChatbotKnowledge chatbotKnowledge, String chatbotSessionId) {
        if (chatbotKnowledge == null) {
            return null;
        }

        List<LiveKnowledgeInstance> liveKnowledgeInstances =
                chatbotSessionId != null
                        ? liveKnowledgeInstanceRepository.findAllByChatbotKnowledgeAndChatbotSessionIdAndObsolete(chatbotKnowledge, chatbotSessionId, false)
                        : liveKnowledgeInstanceRepository.findAllByChatbotKnowledgeAndObsolete(chatbotKnowledge, false);

        if (liveKnowledgeInstances.isEmpty()) {
            return null;
        }

        if (liveKnowledgeInstances.size() > 1) {
            logger.info("Multiple live knowledge instances found for chatbot knowledge ID: {}", chatbotKnowledge.getId());
            liveKnowledgeInstances.forEach(this::markObsolete);
            return null;
        }

        LiveKnowledgeInstance liveKnowledgeInstance = liveKnowledgeInstances.get(0);

        if (checkIfExpired(liveKnowledgeInstance)) {
            markObsolete(liveKnowledgeInstance);
            return null;
        }

        return liveKnowledgeInstance;
    }


    private boolean checkIfExpired(LiveKnowledgeInstance liveKnowledgeInstance) {
        if (liveKnowledgeInstance == null) return false;
        Instant createTs = Instant.ofEpochMilli(liveKnowledgeInstance.getCreateTs());
        Long maxAgeMinutes = liveKnowledgeInstance.getChatbotKnowledge().getLiveKnowledgeProperties().getMaxAgeMinutes();
        if (maxAgeMinutes == null || maxAgeMinutes <= 0) return false;
        Instant maxAgeTs = createTs.plusSeconds(maxAgeMinutes * 60);
        return Instant.now().isAfter(maxAgeTs);
    }


    /**
     * Marks a live knowledge instance as obsolete by setting its status to obsolete, updating the obsolete timestamp,
     * and removing all associated embeddings from the embedding store.
     *
     * @param liveKnowledgeInstance
     */
    public void markObsolete(LiveKnowledgeInstance liveKnowledgeInstance) {
        if (liveKnowledgeInstance == null || liveKnowledgeInstance.isObsolete()) return;

        //DELETE ALL THE EMBEDDINGS OF THE OBSOLETED LIVE KNOWLEDGE
        if (liveKnowledgeInstance.getEmbeddingsIdList() != null && !liveKnowledgeInstance.getEmbeddingsIdList().isEmpty()) {
            List<String> embeddingIds = Arrays.asList(liveKnowledgeInstance.getEmbeddingsIdList().split(","));
            embeddingStore.removeAll(embeddingIds);
        }

        liveKnowledgeInstance.setObsolete(true);
        liveKnowledgeInstance.setObsoleteTs(Instant.now().toEpochMilli());
        liveKnowledgeInstanceRepository.save(liveKnowledgeInstance);
    }



}
