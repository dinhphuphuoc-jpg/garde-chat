package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.descriptors.VideoViewingEventLogDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.entities.VideoViewingEventLog;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.repository.ChatbotMediaRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import edu.utah.uauthorbot.repository.VideoViewingEventLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

@Service
public class VideoViewingEventLogService {

    private final ChatbotMediaRepository chatbotMediaRepository;
    private final ChatbotSessionRepository chatbotSessionRepository;
    private final VideoViewingEventLogRepository videoViewingEventLogRepository;

    public VideoViewingEventLogService(
            ChatbotMediaRepository chatbotMediaRepository,
            ChatbotSessionRepository chatbotSessionRepository,
            VideoViewingEventLogRepository videoViewingEventLogRepository) {
        this.chatbotMediaRepository = chatbotMediaRepository;
        this.chatbotSessionRepository = chatbotSessionRepository;
        this.videoViewingEventLogRepository = videoViewingEventLogRepository;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    public void create(VideoViewingEventLogDescriptor videoViewingEventLogDescriptor) {
        String sessionId = videoViewingEventLogDescriptor.getChatbotSessionId();
        if (sessionId == null) return;
        ChatbotSession chatbotSession = chatbotSessionRepository.findById(sessionId).orElse(null);
        if (chatbotSession == null) {
            logger.error("Error creating video viewing event log. Chatbot session id "+sessionId+" not found.");
            return;
        }

        if (chatbotSession.getStatus() != ChatbotSessionStatus.IN_PROGRESS) {
            logger.error("Error creating video viewing event log. Chatbot session id "+sessionId+" not in progress.");
            return;
        }

        VideoViewingEventLog eventLog = new VideoViewingEventLog();
        eventLog.setId(UUID.randomUUID().toString());
        eventLog.setChatbotSession(chatbotSession);
        eventLog.setEventType(videoViewingEventLogDescriptor.getEventType());
        eventLog.setEventTs(new Date());
        eventLog.setVideoSecondsAtEvent(videoViewingEventLogDescriptor.getVideoTimeInSecondsAtEvent());
        eventLog.setVideoId(videoViewingEventLogDescriptor.getVideoId());
        videoViewingEventLogRepository.save(eventLog);
        logger.info("Video viewing event log created.");
    }

    public void deleteBySessionId(String sessionId) {
        videoViewingEventLogRepository.deleteByChatbotSessionId(sessionId);
    }


}