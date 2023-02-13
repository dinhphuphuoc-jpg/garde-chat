package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.SftpCall;
import edu.utah.uauthorbot.model.enums.CallStatus;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface SftpCallRepository extends CrudRepository<SftpCall, String> {
//    Callback deleteCallbackByChatbotSessionId (String chatbotSessionId);
    SftpCall findSftpCallByChatbotSessionId(String chatbotSessionId);
    List<SftpCall> findAllByStatus(CallStatus status);
    List<SftpCall> findAllByStatusAndAttemptsIsLessThanEqual(CallStatus status, int maxAttempts);
}

