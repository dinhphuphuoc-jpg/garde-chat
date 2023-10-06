package edu.utah.uauthorbot.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import edu.utah.uauthorbot.adapters.LocalDateAdapter;
import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatGptCompletionLegacy;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.Map;

@Service
public class SerializationImpl implements Serialization {
    private Gson gson;

    private Gson getGson() {
        if (gson == null) {
            gson = new GsonBuilder()
//                    .setPrettyPrinting()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .create();
        }
        return gson;

    }

//    @Override
//    public String serializeChatbotSessionDescriptor(ChatbotSessionDescriptor chatbotSessionDescriptor) {
//        String jsonString = getGson().toJson(chatbotSessionDescriptor);
//        return jsonString;
//    }

//    @Override
//    public String serializeMediaContent(MediaContent mediaContent) {
//        String jsonString = getGson().toJson(mediaContent);
//        return jsonString;
//    }


//    @Override
//    public MediaContent deserializeMediaContent(String json) {
//        MediaContent mediaContent = getGson().fromJson(json, MediaContent.class);
//        return mediaContent;
//    }

    @Override
    public <T> T deserializeFromJson(String json, Class<T> pojoClass) {
        return gson.fromJson(json, pojoClass);
    }


//    @Override
//    public String serializeChatGptCompletion(ChatCompletionRequest chatCompletionRequest) {
//        String jsonString = getGson().toJson(chatCompletionRequest);
//        return jsonString;
//    }

    @Override
    public String serializePojo(Object object) {
        String jsonString = getGson().toJson(object);
        return jsonString;
    }


//    @Override
//    public ChatCompletionRequest deserializeChatGptCompletion(String json) {
//        ChatCompletionRequest chatCompletionRequest = getGson().fromJson(json, ChatCompletionRequest.class);
//        return chatCompletionRequest;
//    }
//
//
//    @Override
//    public String serializeChatGptCompletionLegacy(ChatGptCompletionLegacy chatGptCompletionLegacy) {
//        String jsonString = getGson().toJson(chatGptCompletionLegacy);
//        return jsonString;
//    }
//
//    @Override
//    public ChatGptCompletionLegacy deserializeChatGptCompletionLegacy(String json) {
//        ChatGptCompletionLegacy chatGptCompletionLegacy = getGson().fromJson(json, ChatGptCompletionLegacy.class);
//        return chatGptCompletionLegacy;
//    }
//
//
//    @Override
//    public String serializeProperties(Properties properties) {
//        String jsonString = getGson().toJson(properties);
//        return jsonString;
//    }
//
//    @Override
//    public Properties deserializeProperties(String json) {
//        Properties properties = getGson().fromJson(json, Properties.class);
//        return properties;
//    }
//
//    @Override
//    public String serializeDataSlots(Map<String, Object> dataSlotsMap) {
//        String jsonString = getGson().toJson(dataSlotsMap);
//        return jsonString;
//    }
//
//    @Override
//    public Map<String, Object> deserializeDataSlots(String json) {
//        Type slotMapType = new TypeToken<Map<String, Object>>() {}.getType();
//        Map<String, Object> dataSlotsValueMap = getGson().fromJson(json, slotMapType);
//        return dataSlotsValueMap;
//    }

    @Override
    public Object[] deserializeArray(String json) {
        Type type = new TypeToken<Object[]>() {}.getType();
        Object[] objects = getGson().fromJson(json, type);
        return objects;
    }

//    @Override
//    public String serializeTranscript(Transcript transcript) {
//        String jsonString = getGson().toJson(transcript);
//        return jsonString;
//    }
//
//    @Override
//    public Transcript deserializeTranscript(String json) {
//        Transcript transcript = getGson().fromJson(json, Transcript.class);
//        return transcript;
//    }

}
