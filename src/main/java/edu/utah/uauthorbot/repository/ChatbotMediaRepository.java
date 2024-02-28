package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ChatbotMediaRepository extends CrudRepository<ChatbotMedia, String> {
    List<ChatbotMedia> findAllByChatbot(Chatbot chatbot);
    void deleteAllByChatbot(Chatbot chatbot);
}

