package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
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
            language = valuesMap.get("language").toLowerCase();
        }
        try {
            String chatbotIdPrimaryKey = null;
            ChatbotDescriptor chatbotDescriptor = this.chatbotService.getChatbotById(chatbotId, false);
            if (chatbotDescriptor != null) {
                chatbotIdPrimaryKey = chatbotDescriptor.getId();
            } else {
                chatbotIdPrimaryKey = this.chatbotService.getChatbotIdByUrlId(chatbotId);
            }

            if (chatbotIdPrimaryKey == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Map<String, Object> returnContentMap = this.chatbotMediaService.getMediaContentByName(mediaName, chatbotIdPrimaryKey, language);
            if (returnContentMap == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Object returnContent = returnContentMap.get("content");
            String mimeType = (String) returnContentMap.get("mimeType");
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(mimeType));

            this.chatbotMediaAccessLogService.create(mediaName, chatbotIdPrimaryKey, valuesMap);

            return new ResponseEntity<>(returnContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
