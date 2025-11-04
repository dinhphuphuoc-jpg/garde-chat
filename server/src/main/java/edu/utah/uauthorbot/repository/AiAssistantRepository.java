package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.AiAssistant;
import edu.utah.uauthorbot.model.entities.Chatbot;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface AiAssistantRepository extends CrudRepository<AiAssistant, String> {
    List<AiAssistant> findAllByChatbot(Chatbot chatbot);
    void deleteAllByChatbot(Chatbot chatbot);
    Optional<AiAssistant> findByChatbotAndName(Chatbot chatbot, String name);
}