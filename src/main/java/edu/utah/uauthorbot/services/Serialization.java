package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatGptCompletionLegacy;

import java.util.Map;


public interface Serialization {
//    String serializeChatbotSessionDescriptor(ChatbotSessionDescriptor chatbotSessionDescriptor);
//    String serializeMediaContent(MediaContent mediaContent);
//    String serializeChatGptCompletion(ChatCompletionRequest chatCompletionRequest);
    String serializePojo(Object object);
//    String serializeChatGptCompletionLegacy(ChatGptCompletionLegacy chatGptCompletionLegacy);
//    MediaContent deserializeMediaContent(String json);
//    ChatCompletionRequest deserializeChatGptCompletion(String json);
//    ChatGptCompletionLegacy deserializeChatGptCompletionLegacy(String json);
//    String serializeProperties(Properties properties);
//    Properties deserializeProperties(String json);
//    String serializeDataSlots(Map<String, Object> dataSlotsMap);
//    Map<String, Object> deserializeDataSlots(String json);
//    String serializeTranscript(Transcript transcript);
//    Transcript deserializeTranscript(String json);
    Object[] deserializeArray(String json);
//
    <T> T deserializeFromJson(String json, Class<T> pojoClass);
}