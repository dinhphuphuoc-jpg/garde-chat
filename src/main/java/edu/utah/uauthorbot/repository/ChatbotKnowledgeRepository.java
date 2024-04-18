package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ChatbotKnowledgeRepository extends CrudRepository<ChatbotKnowledge, String> {
    List<ChatbotKnowledge> findAllByChatbot(Chatbot chatbot);
    void deleteAllByChatbot(Chatbot chatbot);
}

