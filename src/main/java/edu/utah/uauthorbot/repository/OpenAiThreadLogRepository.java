package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.OpenAiThreadLog;
import edu.utah.uauthorbot.model.enums.OpenAiThreadLogStatus;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface OpenAiThreadLogRepository extends CrudRepository<OpenAiThreadLog, String> {
    OpenAiThreadLog findOpenAiThreadLogByChatbotSessionId(String chatbotSessionId);
    List<OpenAiThreadLog> findOpenAiThreadLogByStatus(OpenAiThreadLogStatus status);
    void deleteByOpenAiId(String openAiId);
}
