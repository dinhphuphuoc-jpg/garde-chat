package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.LlmMessageHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.Optional;

public interface LlmMessageHistoryRepository extends JpaRepository<LlmMessageHistory, String> {
    Optional<LlmMessageHistory> findBySessionId(String sessionId);
    void deleteByLastUpdateTsBefore(Date lastUpdateTsBefore);
}

