package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.VideoViewingEventLog;
import org.springframework.data.repository.CrudRepository;

public interface VideoViewingEventLogRepository extends CrudRepository<VideoViewingEventLog, String> {
    void deleteByChatbotSessionId(String chatbotSessionId);
}

