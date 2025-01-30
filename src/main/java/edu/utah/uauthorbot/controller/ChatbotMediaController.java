package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.services.ChatbotMediaAccessLogService;
import edu.utah.uauthorbot.services.ChatbotMediaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/media")
public class ChatbotMediaController {
    private final ChatbotMediaService chatbotMediaService;
    private final ChatbotMediaAccessLogService chatbotMediaAccessLogService;

    public ChatbotMediaController(ChatbotMediaService chatbotMediaService, ChatbotMediaAccessLogService chatbotMediaAccessLogService) {
        this.chatbotMediaService = chatbotMediaService;
        this.chatbotMediaAccessLogService = chatbotMediaAccessLogService;
    }

    @GetMapping("/{chatbotId}/{mediaName}")
    public ResponseEntity<Object> getBotMedia(@PathVariable("chatbotId") Long chatbotId, @PathVariable("mediaName") String mediaName, @RequestParam(required = false) Map<String, String> valuesMap) {
        String language = "";
        if (valuesMap.containsKey("language")) {
            language = valuesMap.get("language");
        }
        Object returnContent = this.chatbotMediaService.getMediaContentByName(mediaName, chatbotId, language);
//        mediaContent = mediaContent.replace("data:image/png;base64,", "");
        if (returnContent == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        this.chatbotMediaAccessLogService.create(mediaName, chatbotId, valuesMap);
        return new ResponseEntity<>(returnContent, HttpStatus.OK);
    }
}
