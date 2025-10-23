package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.entities.SmsSession;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface SmsSessionRepository extends CrudRepository<SmsSession, String> {
    List<SmsSession> findAllByPhoneNumber(String phoneNumber);
//    List<SmsSession> findAllByChatbotSession(ChatbotSession chatbotSession);
    Optional<SmsSession> findByChatbotSession(ChatbotSession chatbotSession);
}

