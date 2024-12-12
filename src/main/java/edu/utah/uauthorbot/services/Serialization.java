package edu.utah.uauthorbot.services;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.List;

@Service
public class Serialization {
    private final Gson gson;

    public Serialization(Gson gson) {
        this.gson = gson;
    }

    public <T> T deserializeFromJson(String json, Class<T> pojoClass) {
        return gson.fromJson(json, pojoClass);
    }

    public <T> T deserializeFromObject(Object object, Class<T> pojoClass) {
        return gson.fromJson( gson.toJson(object), pojoClass);
    }

    public String serializePojo(Object object) {
        String jsonString = gson.toJson(object);
        return jsonString;
    }

    public Object[] deserializeArray(String json) {
        Type type = new TypeToken<Object[]>() {}.getType();
        Object[] objects = gson.fromJson(json, type);
        return objects;
    }

    public <T> List<T> deserializeListFromJson(String json, Class<T> elementType) {
        // Define the type of the List with the specified class type
        Type listType = TypeToken.getParameterized(List.class, elementType).getType();

        // Deserialize the JSON string into a List of objects
        List<T> resultList = gson.fromJson(json, listType);

        return resultList;
    }


}
