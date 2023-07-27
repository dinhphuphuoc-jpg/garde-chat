package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;

import edu.utah.uauthorbot.model.entities.LargeLanguageModel;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ChatbotLargeLanguageModelRepository extends CrudRepository<LargeLanguageModel, String> {
    List<LargeLanguageModel> findAllByChatbot(Chatbot chatbot);
}

