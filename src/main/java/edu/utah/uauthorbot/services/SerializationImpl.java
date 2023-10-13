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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class SerializationImpl implements Serialization {
    @Autowired
    private Gson gson;

    @Override
    public <T> T deserializeFromJson(String json, Class<T> pojoClass) {
        return gson.fromJson(json, pojoClass);
    }

    @Override
    public String serializePojo(Object object) {
        String jsonString = gson.toJson(object);
        return jsonString;
    }

    @Override
    public Object[] deserializeArray(String json) {
        Type type = new TypeToken<Object[]>() {}.getType();
        Object[] objects = gson.fromJson(json, type);
        return objects;
    }

    @Override
    public <T> List<T> deserializeListFromJson(String json, Class<T> elementType) {
        Gson gson = new Gson();

        // Define the type of the List with the specified class type
        Type listType = TypeToken.getParameterized(List.class, elementType).getType();

        // Deserialize the JSON string into a List of objects
        List<T> resultList = gson.fromJson(json, listType);

        return resultList;
    }


}
