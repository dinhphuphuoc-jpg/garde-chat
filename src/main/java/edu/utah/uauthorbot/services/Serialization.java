package edu.utah.uauthorbot.services;

import java.util.List;


public interface Serialization {
    String serializePojo(Object object);
    Object[] deserializeArray(String json);
    <T> T deserializeFromJson(String json, Class<T> pojoClass);
    <T> T deserializeFromObject(Object object, Class<T> pojoClass);
    <T> List<T> deserializeListFromJson(String json, Class<T> elementType);
}