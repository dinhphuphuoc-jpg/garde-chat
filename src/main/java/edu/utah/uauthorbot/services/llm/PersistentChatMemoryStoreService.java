package edu.utah.uauthorbot.services.llm;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import edu.utah.uauthorbot.model.entities.LlmMessageHistory;
import edu.utah.uauthorbot.repository.LlmMessageHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static dev.langchain4j.data.message.ChatMessageDeserializer.messagesFromJson;
import static dev.langchain4j.data.message.ChatMessageSerializer.messagesToJson;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Transactional
@Service
public class PersistentChatMemoryStoreService  implements ChatMemoryStore {
    private final LlmMessageHistoryRepository llmMessageHistoryRepository;

    public PersistentChatMemoryStoreService(LlmMessageHistoryRepository llmMessageHistoryRepository) {
        this.llmMessageHistoryRepository = llmMessageHistoryRepository;
    }

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        LlmMessageHistory llmMessageHistory = llmMessageHistoryRepository.findBySessionId((String) memoryId).orElse(null);
        if (llmMessageHistory == null) {
            return new java.util.ArrayList<>();
        }

        String json = llmMessageHistory.getMessages();
        return messagesFromJson(json);
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        LlmMessageHistory llmMessageHistory = llmMessageHistoryRepository.findBySessionId((String) memoryId).orElse(null);
        Date currentDate = new Date();
        if (llmMessageHistory == null) {
            llmMessageHistory = new LlmMessageHistory();
            llmMessageHistory.setId(UUID.randomUUID().toString());
            llmMessageHistory.setSessionId((String) memoryId);
            llmMessageHistory.setCreateTs(currentDate);
        }

        llmMessageHistory.setLastUpdateTs(currentDate);
        llmMessageHistory.setMessages(messagesToJson(messages));

        llmMessageHistoryRepository.save(llmMessageHistory);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        LlmMessageHistory llmMessageHistory = llmMessageHistoryRepository.findBySessionId((String) memoryId).orElse(null);
        if (llmMessageHistory == null) {
            return;
        }
        llmMessageHistoryRepository.delete(llmMessageHistory);
    }
}
