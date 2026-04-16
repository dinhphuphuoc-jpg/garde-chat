package edu.utah.uauthorbot.services;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotKnowledgeDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.enums.ContentSearchType;
import edu.utah.uauthorbot.model.enums.KnowledgeType;
import edu.utah.uauthorbot.repository.ChatbotKnowledgeRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.LiveKnowledgeInstanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

/**
 * Implementation of the ChatbotKnowledgeService interface that provides operations for managing chatbot knowledge.
 */
@Service
public class ChatbotKnowledgeService {

    private final ChatbotRepository chatbotRepository;
    private final ChatbotCustodianService chatbotCustodianService;
    private final ChatbotKnowledgeRepository chatbotKnowledgeRepository;
    private final LiveKnowledgeInstanceRepository liveKnowledgeInstanceRepository;
    private final DescriptorService descriptorService;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore embeddingStore;

    @Value("${uauthorbot.llmserver.knowledge-max-content-size-mbytes:1}")
    private long knowledgeMaxContentSizeMBytes;

    public ChatbotKnowledgeService(
            ChatbotRepository chatbotRepository,
            ChatbotCustodianService chatbotCustodianService,
            ChatbotKnowledgeRepository chatbotKnowledgeRepository,
            LiveKnowledgeInstanceRepository liveKnowledgeInstanceRepository,
            DescriptorService descriptorService,
            EmbeddingModel embeddingModel,
            EmbeddingStore embeddingStore) {
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianService = chatbotCustodianService;
        this.chatbotKnowledgeRepository = chatbotKnowledgeRepository;
        this.liveKnowledgeInstanceRepository = liveKnowledgeInstanceRepository;
        this.descriptorService = descriptorService;
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
    }


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    
    public List<ChatbotKnowledgeDescriptor> getAll(String chatbotId, boolean includeKnowledgeText) throws ChatbotException {
        return this.getAllKnowledgeByChatbot(chatbotId, true, includeKnowledgeText);
    }

    private List<ChatbotKnowledgeDescriptor> getAllKnowledgeByChatbot(String chatbotId, boolean enforceCustodianshipVerification, boolean includeKnowledgeText) throws ChatbotException {
        ChatbotDescriptor chatbot = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbot == null)
            return null;
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbot);

        List<ChatbotKnowledgeDescriptor> chatbotLargeLanguageModelDescriptors = new ArrayList<>();
        chatbotKnowledgeRepository.findAllByChatbot( descriptorService.buildChatbot(chatbot)).stream().forEach(knowledge -> {
            chatbotLargeLanguageModelDescriptors.add(new ChatbotKnowledgeDescriptor(knowledge, includeKnowledgeText));
        } );
        return chatbotLargeLanguageModelDescriptors;
    }

    
    public ChatbotKnowledgeDescriptor getByUrlId(String id, String chatbotUrlId) {
        String chatbotId = this.chatbotRepository.findChatbotByUrlId(chatbotUrlId).get().getId();
        return this.getById(id, chatbotId);
    }

    
    public ChatbotKnowledgeDescriptor getById(String id, String chatbotId) {
        ChatbotDescriptor chatbot = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null) );
        if (chatbot == null)
            return null;
        Optional<ChatbotKnowledge> optionalKnowledge = this.chatbotKnowledgeRepository.findById(id);
        if (optionalKnowledge.isEmpty()) {
            return null;
        }
        ChatbotKnowledge chatbotKnowledge = optionalKnowledge.get();
        if (!chatbotId.equals( chatbotKnowledge.getChatbot().getId()))
            return null;
        return new ChatbotKnowledgeDescriptor(chatbotKnowledge, true);
    }


    /**
     * Creates a new ChatbotKnowledge object and saves it to the database.
     * Also persists the knowledge as an OpenAI file.
     * Throws ChatbotException if the chatbot with the given ID does not exist,
     * if the logged user is not the custodian of the chatbot, or if there is
     * any error during the creation process.
     *
     * @param chatbotKnowledgeDescriptor The descriptor containing the details of the ChatbotKnowledge
     * @param chatbotId The ID of the chatbot associated with the knowledge
     * @throws ChatbotException If there is an error during the creation process
     * @return The ID of the knowledge just created.
     */
    public ChatbotKnowledgeDescriptor create(ChatbotKnowledgeDescriptor chatbotKnowledgeDescriptor, String chatbotId, boolean enforceCustodianshipCheck) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null) );
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        if (enforceCustodianshipCheck) {
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        }
        validateKnowledgeTextMaxSize(chatbotKnowledgeDescriptor.getKnowledgeText());

        ChatbotKnowledge chatbotKnowledge = new ChatbotKnowledge(chatbotKnowledgeDescriptor);
        chatbotKnowledge.setChatbot(descriptorService.buildChatbot(chatbotDescriptor));
        chatbotKnowledge.setId(UUID.randomUUID().toString());
        if (chatbotKnowledgeDescriptor.getReferenceId() == null || chatbotKnowledgeDescriptor.getReferenceId().isEmpty()) {
            chatbotKnowledge.setReferenceId(UUID.randomUUID().toString());
        }
        chatbotKnowledge.setContentSearchType(chatbotKnowledgeDescriptor.getContentSearchType());

        try {
            if (chatbotKnowledge.getKnowledgeType() != KnowledgeType.LIVEDATA)
                this.classifyTextContentAndIngestAndEmbedLocalContentIfNecessary(chatbotKnowledge);
            chatbotKnowledgeRepository.save(chatbotKnowledge);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Error creating chatbot knowledge.", ex.getMessage());
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_KNOWLEDGE_DUPLICATED_LABEL);
        } catch (Exception ex) {
            logger.error("Error creating chatbot LLM.", ex.getMessage() + ". "+  ex.getLocalizedMessage() ) ;
        }
        return new ChatbotKnowledgeDescriptor(chatbotKnowledge, false);
    }


    /***
     * This function gets the content and of the chatbot knowledge and generates embeddings following the format
     * 1. Gets the content and generates splits in segments of paragraph sizes. we want no more than 512 tokens
     * per paragraph
     * 2. One embedding is generated per paragraph, and that embedding will contain metadata to identify the source of the
     * content, this ID is the ID of the knowledge content.
     * @param chatbotKnowledge
     */
    private void classifyTextContentAndIngestAndEmbedLocalContentIfNecessary(ChatbotKnowledge chatbotKnowledge) {
        deleteEmbeddingsIfAny(chatbotKnowledge);
        if (chatbotKnowledge.getKnowledgeText() == null || chatbotKnowledge.getKnowledgeText().trim().isEmpty() || chatbotKnowledge.getKnowledgeText().trim().isBlank())
            return;

        DocumentByParagraphSplitter splitter = new DocumentByParagraphSplitter(1024, 0);
        Metadata metadata = new Metadata();
        metadata.put("chatbot_knowledge_id", chatbotKnowledge.getId());
        metadata.put("chatbot_knowledge_reference_id", chatbotKnowledge.getReferenceId());
        metadata.put("chatbot_id", chatbotKnowledge.getChatbot().getId());

        ContentSearchType contentSearchType = chatbotKnowledge.getContentSearchType();

        if (contentSearchType == ContentSearchType.SEMANTIC || contentSearchType == ContentSearchType.HYBRID) {
            metadata.put("embed_ts_ms", Instant.now().toEpochMilli());
            Document document = Document.from(chatbotKnowledge.getKnowledgeText(), metadata);
            List<TextSegment> textSegments = splitter.split(document);
            List<String> embedIds = new ArrayList<>();
            for (TextSegment textSegment : textSegments) {
                Embedding embedding = embeddingModel.embed(textSegment).content();
                String embeddingId = embeddingStore.add(embedding, textSegment);
                embedIds.add(embeddingId);
            }
            chatbotKnowledge.setEmbeddingsIdList(String.join(",", embedIds));
            logger.info("Stored new embeddings for knowledge id: " + chatbotKnowledge.getId());
        }
    }

    public void update(ChatbotKnowledgeDescriptor chatbotKnowledgeDescriptor, String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        //need to make sure the media is present on the current chatbot.
        ChatbotKnowledge knowledgeToUpdate = chatbotKnowledgeRepository.findById(chatbotKnowledgeDescriptor.getId()).orElse(null);
        if (knowledgeToUpdate == null || !chatbotId.equals(knowledgeToUpdate.getChatbot().getId())) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_KNOWLEDGE_DOES_NOT_EXIST);
        }

        knowledgeToUpdate.setName(chatbotKnowledgeDescriptor.getName());
        validateKnowledgeTextMaxSize(chatbotKnowledgeDescriptor.getKnowledgeText());
        knowledgeToUpdate.setKnowledgeText(chatbotKnowledgeDescriptor.getKnowledgeText());
        knowledgeToUpdate.setKnowledgeType(chatbotKnowledgeDescriptor.getKnowledgeType());
        knowledgeToUpdate.setLiveKnowledgeProperties(chatbotKnowledgeDescriptor.getLiveKnowledgeProperties() );
        knowledgeToUpdate.setContentSearchType(chatbotKnowledgeDescriptor.getContentSearchType());

        if (knowledgeToUpdate.getKnowledgeType() != KnowledgeType.LIVEDATA) {
            classifyTextContentAndIngestAndEmbedLocalContentIfNecessary(knowledgeToUpdate);
        }

        markLiveKnowledgeObsoleteIfAny(knowledgeToUpdate);
        chatbotKnowledgeRepository.save(knowledgeToUpdate);
    }

    /**
     * Marks a live knowledge instance as obsolete by setting its status to obsolete, updating the obsolete timestamp,
     * and removing all associated embeddings from the embedding store.
     *
     * @param chatbotKnowledge
     */
    public void markLiveKnowledgeObsoleteIfAny(ChatbotKnowledge chatbotKnowledge) {
        if (chatbotKnowledge == null) return;

        liveKnowledgeInstanceRepository.findAllByChatbotKnowledge(chatbotKnowledge).stream().forEach( liveKnowledgeInstance -> {
            if (liveKnowledgeInstance.isObsolete()) return;
            liveKnowledgeInstance.setObsolete(true);
            if (liveKnowledgeInstance.getEmbeddingsIdList() != null && !liveKnowledgeInstance.getEmbeddingsIdList().isEmpty()) {
                List<String> embeddingIds = Arrays.asList(liveKnowledgeInstance.getEmbeddingsIdList().split(","));
                liveKnowledgeInstance.setObsoleteTs(Instant.now().toEpochMilli());
                embeddingStore.removeAll(embeddingIds);
            }
            liveKnowledgeInstanceRepository.save(liveKnowledgeInstance);
        });

    }


    public void delete(String id, String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null) );
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        Optional<ChatbotKnowledge> optionalChatbotKnowledge = chatbotKnowledgeRepository.findById(id);
        if (!optionalChatbotKnowledge.isPresent())
            return;
        ChatbotKnowledge chatbotKnowledge = optionalChatbotKnowledge.get();

        chatbotKnowledgeRepository.deleteById(id);
        //delete embeddings if any
        deleteEmbeddingsIfAny(chatbotKnowledge);
    }

    private void deleteEmbeddingsIfAny(ChatbotKnowledge chatbotKnowledge) {
        if (chatbotKnowledge.getEmbeddingsIdList() != null && !chatbotKnowledge.getEmbeddingsIdList().isEmpty()) {
            List<String> embeddingIds = Arrays.asList(chatbotKnowledge.getEmbeddingsIdList().split(","));
            embeddingStore.removeAll(embeddingIds);
            logger.info("Deleted embeddings for knowledge id: " + chatbotKnowledge.getId());
        }
    }

    private void validateKnowledgeTextMaxSize(String knowledgeText) throws ChatbotException {
        if (knowledgeText == null || knowledgeText.trim().isEmpty()) {
            return;
        }

        long maxAllowedBytes = knowledgeMaxContentSizeMBytes * 1024 * 1024;
        long knowledgeTextSizeBytes = knowledgeText.getBytes(StandardCharsets.UTF_8).length;

        if (knowledgeTextSizeBytes > maxAllowedBytes) {
            logger.warn(
                    "Knowledge content size {} bytes exceeds configured max {} bytes ({} MB).",
                    knowledgeTextSizeBytes,
                    maxAllowedBytes,
                    knowledgeMaxContentSizeMBytes
            );
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_KNOWLEDGE_CONTENT_TOO_LARGE);
        }
    }
}
