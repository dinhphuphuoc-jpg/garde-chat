package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Callback;
import edu.utah.uauthorbot.model.enums.CallStatus;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface CallbackRepository extends CrudRepository<Callback, String> {
//    Callback deleteCallbackByChatbotSessionId (String chatbotSessionId);
    List<Callback> findCallbackByChatbotSessionId(String chatbotSessionId);
    List<Callback> findAllByStatus(CallStatus status);
    List<Callback> findAllByStatusAndAttemptsIsLessThanEqual(CallStatus status, int maxAttempts);
}

