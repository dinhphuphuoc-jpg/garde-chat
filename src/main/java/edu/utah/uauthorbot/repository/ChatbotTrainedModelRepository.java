package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotTrainedModel;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;


public interface ChatbotTrainedModelRepository extends CrudRepository<ChatbotTrainedModel, String> {
    Optional<ChatbotTrainedModel> findChatbotTrainedModelByChatbotAndIsCurrent(Chatbot chatbot, boolean isCurrent);
}

