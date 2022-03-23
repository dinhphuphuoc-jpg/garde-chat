package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.Chatbot;
import org.springframework.data.repository.CrudRepository;

public interface ChatbotRepository extends CrudRepository<Chatbot, Long> {
}

