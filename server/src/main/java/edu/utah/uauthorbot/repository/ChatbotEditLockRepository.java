package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.ChatbotEditLock;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ChatbotEditLockRepository extends CrudRepository<ChatbotEditLock, String> {
    void deleteAllByUserId(String userId);
    List<ChatbotEditLock> findAllByChatbotId(String chatbotId);
}

