package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.model.entities.ChatbotMediaAccessLog;
import edu.utah.uauthorbot.repository.ChatbotMediaAccessLogRepository;
import edu.utah.uauthorbot.repository.ChatbotMediaRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ChatbotMediaAccessLogService {
    private final ChatbotSecretService chatbotSecretService;
    private final ChatbotMediaAccessLogRepository chatbotMediaAccessLogRepository;
    private final ChatbotMediaRepository chatbotMediaRepository;
    private final ChatbotRepository chatbotRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public ChatbotMediaAccessLogService(ChatbotSecretService chatbotSecretService, ChatbotMediaAccessLogRepository chatbotMediaAccessLogRepository, ChatbotMediaRepository chatbotMediaRepository, ChatbotRepository chatbotRepository) {
        this.chatbotSecretService = chatbotSecretService;
        this.chatbotMediaAccessLogRepository = chatbotMediaAccessLogRepository;
        this.chatbotMediaRepository = chatbotMediaRepository;
        this.chatbotRepository = chatbotRepository;
    }

    /**
     * Creates a new chatbot media access log entry based on the provided media name, chatbot ID,
     * and additional parameters. If the specified media name does not exist for the given chatbot ID,
     * an error is logged, and no action is performed.
     *
     * @param mediaName the name of the media associated with the chatbot
     * @param chatbotId the unique identifier of the chatbot
     * @param parameters a map of additional parameters related to the media access
     * @throws ChatbotException if an error occurs while processing the chatbot media or access log
     */
    public void create(String mediaName, String chatbotId, Map<String, String> parameters) {
        ChatbotMedia chatbotMedia = this.getMediaByChatbotAndName(chatbotId, mediaName);
        if (chatbotMedia == null) {
            logger.error("Error creating chatbot media access log. Chatbot media name "+mediaName+" not found for chatbot id "+chatbotId+".");
            return;
        }
        ChatbotMediaAccessLog chatbotMediaAccessLog = new ChatbotMediaAccessLog();
        chatbotMediaAccessLog.setId(UUID.randomUUID().toString());
        chatbotMediaAccessLog.setAccessTs(new Date());
        chatbotMediaAccessLog.setMediaAccessParameters(parameters);
        chatbotMediaAccessLog.setChatbotMedia(chatbotMedia);
        chatbotMediaAccessLogRepository.save(chatbotMediaAccessLog);
    }

    /**
     * Generates a report of media access information associated with a given chatbot and media name.
     * The method retrieves media access logs and filters them based on the provided parameters.
     *
     * @param mediaName the name of the media to generate the access report for
     * @param chatbotUrlId the unique identifier of the chatbot's URL
     * @param chatbotSecret the secret key to validate the chatbot credentials
     * @param parameters a map of filtering criteria to filter the media access logs
     * @return a list of maps where each map contains details of a media access log, including log ID, timestamp, and parameters
     * @throws ChatbotException if the chatbot or media associated with the specified details does not exist,
     *                          or if the chatbot secret validation fails
     */
    public List<Map<String, Object>> getMediaAccessReport(String mediaName, String chatbotUrlId, String chatbotSecret, Map<String, String> parameters) throws ChatbotException {
        Chatbot chatbot = chatbotRepository.findChatbotByUrlId(chatbotUrlId).orElse(null);
        if (chatbot == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        }
        chatbotSecretService.getChatbotValidatingSecret(chatbot.getId(), chatbotSecret);

        ChatbotMedia chatbotMedia= chatbotMediaRepository.findByChatbotAndName(chatbot, mediaName).orElse(null);

        if (chatbotMedia == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_MEDIA_DOES_NOT_EXIST);
        }

        List<ChatbotMediaAccessLog> mediaAccessLogs = chatbotMediaAccessLogRepository.findAllByChatbotMedia(chatbotMedia);

        List<Map<String, Object>> mediaAccessReport = new ArrayList<>();

        for (ChatbotMediaAccessLog mediaAccessLog : mediaAccessLogs) {
            if (parameters != null && !parameters.isEmpty()) {
                if (!isSubset(mediaAccessLog.getMediaAccessParameters(), parameters)) {
                    continue;
                }
            }
            Map<String, Object> mediaAccessReportEntry = new HashMap<>();
            mediaAccessReportEntry.put("id", mediaAccessLog.getId());
            mediaAccessReportEntry.put("accessTs", mediaAccessLog.getAccessTs());
            mediaAccessReportEntry.put("mediaAccessParameters", mediaAccessLog.getMediaAccessParameters());
            mediaAccessReport.add(mediaAccessReportEntry);
        }

        return mediaAccessReport;
    }

    /**
     * Checks if the second map is a subset of the first map.
     * A map is considered a subset of another if all of its key-value pairs
     * are present in the other map, with matching values for the corresponding keys.
     *
     * @param map1 The map to check against (the superset).
     * @param map2 The map to verify as a subset.
     * @return true if map2 is a subset of map1, false otherwise.
     */
    public static boolean isSubset(Map<String, String> map1, Map<String, String> map2) {
        for (Map.Entry<String, String> entry : map2.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            // Check if map1 contains the key and if the value matches
            if (!map1.containsKey(key) || !map1.get(key).equals(value)) {
                return false;
            }
        }
        // If all entries in map2 are present in map1
        return true;
    }


    /**
     * Retrieves a ChatbotMedia entity based on the provided chatbot ID and media name.
     *
     * @param chatbotId the unique identifier of the chatbot
     * @param name the name of the chatbot media
     * @return the ChatbotMedia entity associated with the given chatbot ID and name, or null if no match is found
     * @throws ChatbotException if an error occurs during the process
     */
    private ChatbotMedia getMediaByChatbotAndName(String chatbotId, String name) {
        Chatbot chatbot = chatbotRepository.findById(chatbotId).orElse(null);
        if (chatbot == null)
            return null;
        return chatbotMediaRepository.findByChatbotAndName(chatbot, name).orElse(null);
    }
}