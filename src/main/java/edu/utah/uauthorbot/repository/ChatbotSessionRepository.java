package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.ChatbotSession;
import org.springframework.data.repository.CrudRepository;

public interface ChatbotSessionRepository extends CrudRepository<ChatbotSession, String> {
}

