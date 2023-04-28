package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.services.ChatbotMediaService;
import edu.utah.uauthorbot.services.ChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/media")
public class ChatbotMediaController {
    @Autowired
    ChatbotService chatbotService;
    @Autowired
    ChatbotMediaService chatbotMediaService;


    @GetMapping("/{chatbotUrlId}/{id}")
    public ResponseEntity<ChatbotMedia> getBot(@PathVariable("chatbotUrlId") String chatbotUrlId, @PathVariable("id") String id) {

        Long chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
        ChatbotMedia chatbotMedia = this.chatbotMediaService.getById(id, chatbotId);
        if (chatbotMedia == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(chatbotMedia, HttpStatus.OK);
    }
}
