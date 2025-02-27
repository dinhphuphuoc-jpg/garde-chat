package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.services.ChatbotMediaAccessLogService;
import edu.utah.uauthorbot.services.ChatbotMediaService;
import edu.utah.uauthorbot.services.ChatbotService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/media")
public class ChatbotMediaController {
    private final ChatbotService chatbotService;
    private final ChatbotMediaService chatbotMediaService;
    private final ChatbotMediaAccessLogService chatbotMediaAccessLogService;

    public ChatbotMediaController(ChatbotService chatbotService, ChatbotMediaService chatbotMediaService, ChatbotMediaAccessLogService chatbotMediaAccessLogService) {
        this.chatbotService = chatbotService;
        this.chatbotMediaService = chatbotMediaService;
        this.chatbotMediaAccessLogService = chatbotMediaAccessLogService;
    }

    @GetMapping("/{chatbotUrlId}/{mediaName}")
    public ResponseEntity<Object> getBotMedia(@PathVariable("chatbotUrlId") String chatbotId, @PathVariable("mediaName") String mediaName, @RequestParam(required = false) Map<String, String> valuesMap) {
        String language = "";
        if (valuesMap.containsKey("language")) {
            language = valuesMap.get("language");
        }
        try {
            Long chatbotIdLong = getLong(chatbotId);
            if (chatbotIdLong == null) {
                chatbotIdLong = this.chatbotService.getChatbotIdByUrlId(chatbotId);
            }
            if (chatbotIdLong == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Map<String, Object> returnContentMap = this.chatbotMediaService.getMediaContentByName(mediaName, chatbotIdLong, language);
            if (returnContentMap == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Object returnContent = returnContentMap.get("content");
            String mimeType = (String) returnContentMap.get("mimeType");
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(mimeType));

            this.chatbotMediaAccessLogService.create(mediaName, chatbotIdLong, valuesMap);

            return new ResponseEntity<>(returnContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Long getChatbotIdFromUrlId(String urlId) {
        return getLong(urlId.substring(urlId.lastIndexOf("/") + 1));
    }

    private Long getLong(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(str); // Try parsing the string to a long
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
