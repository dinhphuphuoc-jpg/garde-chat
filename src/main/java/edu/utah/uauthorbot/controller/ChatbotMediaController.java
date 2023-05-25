package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.services.ChatbotMediaService;
import org.apache.tomcat.util.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/media")
public class ChatbotMediaController {
    @Autowired
    ChatbotMediaService chatbotMediaService;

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
        return new ResponseEntity<>(returnContent, HttpStatus.OK);
    }
}
