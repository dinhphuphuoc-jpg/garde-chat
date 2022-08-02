package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Callback;
import edu.utah.uauthorbot.model.enums.CallbackStatus;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface CallbackRepository extends CrudRepository<Callback, String> {
//    Callback deleteCallbackByChatbotSessionId (String chatbotSessionId);
    Callback findCallbackByChatbotSessionId(String chatbotSessionId);
    List<Callback> findAllByStatus(CallbackStatus status);
    List<Callback> findAllByStatusAndAttemptsIsLessThanEqual(CallbackStatus status, int maxAttempts);
}

