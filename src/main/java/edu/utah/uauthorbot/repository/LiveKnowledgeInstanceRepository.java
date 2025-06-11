package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.ChatbotKnowledge;
import edu.utah.uauthorbot.model.entities.LiveKnowledgeInstance;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

public interface LiveKnowledgeInstanceRepository extends JpaRepository<LiveKnowledgeInstance, String> {
    Optional<LiveKnowledgeInstance> findById(String id);
    List<LiveKnowledgeInstance> findAllByChatbotKnowledgeAndChatbotSessionIdAndObsolete(ChatbotKnowledge chatbotKnowledge, String chatbotSessionId, boolean obsolete);
    List<LiveKnowledgeInstance> findAllByChatbotKnowledgeAndObsolete(ChatbotKnowledge chatbotKnowledge, boolean obsolete);
    List<LiveKnowledgeInstance> findAllByChatbotKnowledge(ChatbotKnowledge chatbotKnowledge);
}
