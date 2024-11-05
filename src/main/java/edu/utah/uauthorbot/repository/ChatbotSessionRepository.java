package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import org.springframework.data.repository.CrudRepository;

import java.util.Date;
import java.util.List;

public interface ChatbotSessionRepository extends CrudRepository<ChatbotSession, String> {
    List<ChatbotSession> findAllByStatus(ChatbotSessionStatus chatbotSessionStatus);
    List<ChatbotSession> findAllByFinishByBeforeAndStatusNot(Date finishBefore, ChatbotSessionStatus chatbotSessionStatus);
    List<ChatbotSession> findAllByChatbot(Chatbot chatbot);
    List<ChatbotSession> findAllByChatbotAndRedcapRecordId(Chatbot chatbot, String redcapRecordId);
}

