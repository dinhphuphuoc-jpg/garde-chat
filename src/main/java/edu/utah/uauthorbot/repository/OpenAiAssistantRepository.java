package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface OpenAiAssistantRepository extends CrudRepository<OpenAiAssistant, String> {
    List<OpenAiAssistant> findAllByChatbot(Chatbot chatbot);
    void deleteAllByChatbot(Chatbot chatbot);
    Optional<OpenAiAssistant> findByChatbotAndAndOpenaiName(Chatbot chatbot, String openaiName);
    Optional<OpenAiAssistant> findByOpenaiId(String openaiId);
}