package edu.utah.uauthorbot.services.llm;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import edu.utah.uauthorbot.model.entities.LlmMessageHistory;
import edu.utah.uauthorbot.repository.LlmMessageHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static dev.langchain4j.data.message.ChatMessageDeserializer.messagesFromJson;
import static dev.langchain4j.data.message.ChatMessageSerializer.messagesToJson;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Transactional
@Service
public class PersistentChatMemoryStoreService  implements ChatMemoryStore {
    private final LlmMessageHistoryRepository llmMessageHistoryRepository;
    /**
     * Number of hours to subtract when determining entries to delete.
     * This value is injected from the `application.properties` file.
     */
    @Value("${uauthorbot.persistent-chat-memory.cleanup.older-than-hours:24}") // Default to 24 hours if not set
    private int olderThanHours;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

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

    /**
     * This method deletes entries from LlmMessageHistory that are older than 24 hours.
     * It is executed every hour using a cron expression.
     */
    @Transactional
    @Scheduled(cron = "0 0 * * * ?") // Every hour on the hour
    public void deleteOldEntries() {
        // Calculate the date 24 hours ago
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.HOUR, -olderThanHours);
        Date cutoffDate = calendar.getTime();

        // Delete entries older than the cutoff date
        llmMessageHistoryRepository.deleteByLastUpdateTsBefore(cutoffDate);
        logger.info("Cron job info: Deleted all conversation memory entries older than "+olderThanHours+" hours.");
    }

}
