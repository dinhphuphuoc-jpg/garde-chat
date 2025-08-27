package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.ChatbotCustodian;
import edu.utah.uauthorbot.model.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatbotCustodianRepository extends JpaRepository<ChatbotCustodian, String> {
    List<ChatbotCustodian> findAllByUser(User user);
    List<ChatbotCustodian> findAllByChatbot_UrlId(String chatbot_UrlId);
    List<ChatbotCustodian> findAllByChatbot_Id(String chatbot_UrlId);
}