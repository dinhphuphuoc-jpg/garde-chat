package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.model.entities.ChatbotMediaAccessLog;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ChatbotMediaAccessLogRepository extends CrudRepository<ChatbotMediaAccessLog, String> {
    List<ChatbotMediaAccessLog> findAllByChatbotMedia(ChatbotMedia chatbotMedia);
}

