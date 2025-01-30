package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface ChatbotMediaRepository extends CrudRepository<ChatbotMedia, String> {
    List<ChatbotMedia> findAllByChatbot(Chatbot chatbot);
    Optional<ChatbotMedia> findByChatbotAndName(Chatbot chatbot, String name);
    void deleteAllByChatbot(Chatbot chatbot);
}

