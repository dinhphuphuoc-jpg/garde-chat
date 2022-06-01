package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.Properties;


public interface Serialization {
    String serializeProperties(Properties properties);
    Properties deserializeProperties(String json);
}
