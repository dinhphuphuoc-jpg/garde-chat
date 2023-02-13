package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;

import java.util.Map;


public interface Serialization {
    String serializeChatbotSessionDescriptor(ChatbotSessionDescriptor chatbotSessionDescriptor);
    String serializeProperties(Properties properties);
    Properties deserializeProperties(String json);
    String serializeDataSlots(Map<String, Object> dataSlotsMap);
    Map<String, Object> deserializeDataSlots(String json);
    String serializeTranscript(Transcript transcript);
    Transcript deserializeTranscript(String json);
    Object[] deserializeArray(String json);
}