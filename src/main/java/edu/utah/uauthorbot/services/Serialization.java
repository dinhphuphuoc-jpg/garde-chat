package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.llm.ChatGptCompletion;
import edu.utah.uauthorbot.model.llm.ChatGptCompletionLegacy;

import java.util.Map;


public interface Serialization {
    String serializeChatbotSessionDescriptor(ChatbotSessionDescriptor chatbotSessionDescriptor);
    String serializeMediaContent(MediaContent mediaContent);
    String serializeChatGptCompletion(ChatGptCompletion chatGptCompletion);
    String serializeChatGptCompletionLegacy(ChatGptCompletionLegacy chatGptCompletionLegacy);
    MediaContent deserializeMediaContent(String json);
    ChatGptCompletion deserializeChatGptCompletion(String json);
    ChatGptCompletionLegacy deserializeChatGptCompletionLegacy(String json);
    String serializeProperties(Properties properties);
    Properties deserializeProperties(String json);
    String serializeDataSlots(Map<String, Object> dataSlotsMap);
    Map<String, Object> deserializeDataSlots(String json);
    String serializeTranscript(Transcript transcript);
    Transcript deserializeTranscript(String json);
    Object[] deserializeArray(String json);
}