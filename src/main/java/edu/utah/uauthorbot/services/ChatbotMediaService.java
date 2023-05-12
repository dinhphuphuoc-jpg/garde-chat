package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.UserDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotMediaDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.model.entities.User;

import java.util.List;
import java.util.Set;


public interface ChatbotMediaService {
    List<ChatbotMediaDescriptor> getAll(Long chatbotId) throws ChatbotException;
    ChatbotMediaDescriptor getById(String id, Long chatbotId);
    ChatbotMediaDescriptor getByUrlId(String id, String chatbotUrlId);
    void create(ChatbotMediaDescriptor chatbotMedia, Long chatbotId) throws ChatbotException;
    void update(ChatbotMediaDescriptor chatbotMedia, Long chatbotId) throws ChatbotException;
    void delete(String id, Long chatbotId) throws ChatbotException;
}