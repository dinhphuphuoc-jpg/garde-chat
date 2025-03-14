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
import edu.utah.uauthorbot.repository.ChatbotKnowledgeRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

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
    private final DescriptorService descriptorService;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore embeddingStore;

    public ChatbotKnowledgeService(
            ChatbotRepository chatbotRepository,
            ChatbotCustodianService chatbotCustodianService,
            ChatbotKnowledgeRepository chatbotKnowledgeRepository,
            DescriptorService descriptorService,
            EmbeddingModel embeddingModel,
            EmbeddingStore embeddingStore) {
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianService = chatbotCustodianService;
        this.chatbotKnowledgeRepository = chatbotKnowledgeRepository;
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

        ChatbotKnowledge chatbotKnowledge = new ChatbotKnowledge(chatbotKnowledgeDescriptor);
        chatbotKnowledge.setChatbot(descriptorService.buildChatbot(chatbotDescriptor));
        chatbotKnowledge.setId(UUID.randomUUID().toString());
        if (chatbotKnowledgeDescriptor.getReferenceId() == null || chatbotKnowledgeDescriptor.getReferenceId().isEmpty()) {
            chatbotKnowledge.setReferenceId(UUID.randomUUID().toString());
        }

        try {
            this.ingestAndEmbedLocalContent2(chatbotKnowledge);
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
     * This function, gets the content and of the chatbot knowledge and generates embeddings folloing the format
     * 1. Gets the content and generates splits in segments of paragraph sizes. we want no more than 512 tokens
     * per paragraph
     * 2. One embedding is generated per paragraph and that embedding will contain metadata to identify the source of the
     * content, this ID is the ID of the knowledge content.
     * @param chatbotKnowledge
     */
    private void ingestAndEmbedLocalContent2(ChatbotKnowledge chatbotKnowledge) {
        deleteEmbeddingsIfAny(chatbotKnowledge);

        DocumentByParagraphSplitter splitter = new DocumentByParagraphSplitter(1024, 0);
        Metadata metadata = new Metadata();
        metadata.put("chatbot_knowledge_id", chatbotKnowledge.getId());
        metadata.put("chatbot_knowledge_reference_id", chatbotKnowledge.getReferenceId());
        metadata.put("chatbot_id", chatbotKnowledge.getChatbot().getId());
        metadata.put("embed_ts_ms", Instant.now().toEpochMilli());
        Document document = new Document(chatbotKnowledge.getKnowledgeText(), metadata);
        List<TextSegment> textSegments = splitter.split(document);
        List<String> embedIds = new ArrayList<>();

        for (TextSegment textSegment : textSegments) {
            Embedding embedding = embeddingModel.embed(textSegment).content();
            String embeddingId = embeddingStore.add(embedding, textSegment);
            embedIds.add(embeddingId);
        }
        chatbotKnowledge.setEmbeddingsIdList(String.join(",", embedIds));
        logger.info("Stored new embeddings for knowledge id: " + chatbotKnowledge.getId());

//        questionTheContent(chatbotKnowledge.getId(),"llama3.2:latest", "");
    }



    private void ingestAndEmbedLocalContent(ChatbotKnowledge chatbotKnowledge) {
//        String filePath = "/Users/u0776346/Desktop/llmtest.txt"; // Update with the actual path to garde.txt

        try {
            // Read all lines from the file
//            List<String> lines = Files.readAllLines(Paths.get(filePath));
            List<TextSegment> tempStore = new ArrayList<>(); // Temporary store for debug
            String line = chatbotKnowledge.getKnowledgeText();

//            for (String line : lines) {
                // Check if the line is not null or blank
                if (line != null && !line.trim().isEmpty()) {
                    System.out.println("===========>");
                    System.out.println(line);

                    // Create a text segment from each line
                    TextSegment textSegment = TextSegment.from(line);

                    System.out.println("textSegment =====>");
                    System.out.println(textSegment);

                    // Generate an embedding for the line
                    Embedding embedding = embeddingModel.embed(line).content();

                    System.out.println("Generated embedding size: " + embedding.vector().length);

                    System.out.println("Generated embedding content: " + Arrays.toString(embedding.vector())); // Debug statement

                    // Add the embedding and the text segment to the embedding store
                    String embeddingId = embeddingStore.add(embedding, textSegment);

//                    System.out.println("embeddingId: " + embeddingId);
//                    tempStore.add(textSegment); // Store for later inspection
//                    questionTheContent(embeddingId,"llama3.2:latest", "");
                }
//            }

            // Log all stored segments for verification
//            System.out.println("Ingested Text Segments:");
//            tempStore.forEach(segment -> System.out.println(segment.text() + "**************") ); // Check what was added

//            return getView(model, "12: Ingesting Local File", "Ingesting data from garde.txt", "OK");

        } catch (Exception e) {
            e.printStackTrace();
//            return getView(model, "12: Ingesting Local File", "Error reading file", e.getMessage());
        }

    }

    public void update(ChatbotKnowledgeDescriptor chatbotKnowledgeDescriptor, String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        //need to make sure the media is present on the current chatbot.
        Optional<ChatbotKnowledge> chatbotKnowledgeOptional = chatbotKnowledgeRepository.findById(chatbotKnowledgeDescriptor.getId());
        ChatbotKnowledge knowledgeToUpdate = chatbotKnowledgeOptional.isPresent() ? chatbotKnowledgeOptional.get() : null;
        if (knowledgeToUpdate == null || !chatbotId.equals(knowledgeToUpdate.getChatbot().getId())) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_KNOWLEDGE_DOES_NOT_EXIST);
        }

        knowledgeToUpdate.setName(chatbotKnowledgeDescriptor.getName());
        knowledgeToUpdate.setKnowledgeText(chatbotKnowledgeDescriptor.getKnowledgeText());

        ingestAndEmbedLocalContent2(knowledgeToUpdate);

        chatbotKnowledgeRepository.save(knowledgeToUpdate);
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
}
