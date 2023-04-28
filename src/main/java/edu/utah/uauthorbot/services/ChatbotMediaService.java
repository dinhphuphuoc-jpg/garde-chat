package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.UserDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.model.entities.User;

import java.util.List;
import java.util.Set;


public interface ChatbotMediaService {
    List<ChatbotMedia> getAll(Long chatbotId) throws ChatbotException;
    ChatbotMedia getById(String id, Long chatbotId);
    ChatbotMedia getByUrlId(String id, String chatbotUrlId);
    void create(ChatbotMedia chatbotMedia, Long chatbotId) throws ChatbotException;
    void update(ChatbotMedia chatbotMedia, Long chatbotId) throws ChatbotException;
    void delete(String id, Long chatbotId) throws ChatbotException;
}