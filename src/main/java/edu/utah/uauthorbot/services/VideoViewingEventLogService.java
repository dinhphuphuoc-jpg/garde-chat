package edu.utah.uauthorbot.services;


import edu.utah.uauthorbot.model.descriptors.VideoViewingEventLogDescriptor;



public interface VideoViewingEventLogService {
    void create(VideoViewingEventLogDescriptor videoViewingEventLogDescriptor);
    void deleteBySessionId(String sessionId);
}