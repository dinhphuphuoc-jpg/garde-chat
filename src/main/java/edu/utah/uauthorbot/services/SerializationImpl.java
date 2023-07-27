package edu.utah.uauthorbot.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import edu.utah.uauthorbot.adapters.LocalDateAdapter;
import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.llm.ChatGptCompletion;
import edu.utah.uauthorbot.model.llm.ChatGptCompletionLegacy;
import org.springframework.stereotype.Service;

import javax.print.attribute.standard.Media;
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

    @Override
    public String serializeChatbotSessionDescriptor(ChatbotSessionDescriptor chatbotSessionDescriptor) {
        String jsonString = getGson().toJson(chatbotSessionDescriptor);
        return jsonString;
    }

    @Override
    public String serializeMediaContent(MediaContent mediaContent) {
        String jsonString = getGson().toJson(mediaContent);
        return jsonString;
    }

    @Override
    public MediaContent deserializeMediaContent(String json) {
        MediaContent mediaContent = getGson().fromJson(json, MediaContent.class);
        return mediaContent;
    }


    @Override
    public String serializeChatGptCompletion(ChatGptCompletion chatGptCompletion) {
        String jsonString = getGson().toJson(chatGptCompletion);
        return jsonString;
    }

    @Override
    public ChatGptCompletion deserializeChatGptCompletion(String json) {
        ChatGptCompletion chatGptCompletion = getGson().fromJson(json, ChatGptCompletion.class);
        return chatGptCompletion;
    }


    @Override
    public String serializeChatGptCompletionLegacy(ChatGptCompletionLegacy chatGptCompletionLegacy) {
        String jsonString = getGson().toJson(chatGptCompletionLegacy);
        return jsonString;
    }

    @Override
    public ChatGptCompletionLegacy deserializeChatGptCompletionLegacy(String json) {
        ChatGptCompletionLegacy chatGptCompletionLegacy = getGson().fromJson(json, ChatGptCompletionLegacy.class);
        return chatGptCompletionLegacy;
    }


    @Override
    public String serializeProperties(Properties properties) {
        String jsonString = getGson().toJson(properties);
        return jsonString;
    }

    @Override
    public Properties deserializeProperties(String json) {
        Properties properties = getGson().fromJson(json, Properties.class);
        return properties;
    }

    @Override
    public String serializeDataSlots(Map<String, Object> dataSlotsMap) {
        String jsonString = getGson().toJson(dataSlotsMap);
        return jsonString;
    }

    @Override
    public Map<String, Object> deserializeDataSlots(String json) {
        Type slotMapType = new TypeToken<Map<String, Object>>() {}.getType();
        Map<String, Object> dataSlotsValueMap = getGson().fromJson(json, slotMapType);
        return dataSlotsValueMap;
    }

    @Override
    public Object[] deserializeArray(String json) {
        Type type = new TypeToken<Object[]>() {}.getType();
        Object[] objects = getGson().fromJson(json, type);
        return objects;
    }

    @Override
    public String serializeTranscript(Transcript transcript) {
        String jsonString = getGson().toJson(transcript);
        return jsonString;
    }

    @Override
    public Transcript deserializeTranscript(String json) {
        Transcript transcript = getGson().fromJson(json, Transcript.class);
        return transcript;
    }

}
