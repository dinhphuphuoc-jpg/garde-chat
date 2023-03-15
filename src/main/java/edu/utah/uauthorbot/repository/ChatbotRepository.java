package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface ChatbotRepository extends CrudRepository<Chatbot, Long> {
    Optional<Chatbot> findChatbotByUrlId(String urlId);
}

