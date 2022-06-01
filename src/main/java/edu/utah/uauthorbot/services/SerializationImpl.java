package edu.utah.uauthorbot.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import edu.utah.uauthorbot.adapters.LocalDateAdapter;
import edu.utah.uauthorbot.model.Properties;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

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
    public String serializeProperties(Properties properties) {
        String jsonString = getGson().toJson(properties);
        return jsonString;
    }

    @Override
    public Properties deserializeProperties(String json) {
        Properties properties = getGson().fromJson(json, Properties.class);
        return properties;
    }

}
