package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface OpenAiAssistantRepository extends CrudRepository<OpenAiAssistant, String> {
    List<OpenAiAssistant> findAllByChatbot(Chatbot chatbot);
}