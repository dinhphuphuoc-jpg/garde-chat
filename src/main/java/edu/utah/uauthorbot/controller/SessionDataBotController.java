package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.ChatbotSessionDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/")
public class SessionDataBotController {
    @Autowired
    ChatbotService chatbotService;
    @Autowired
    ChatbotSessionDataService chatbotSessionDataService;


    @GetMapping("/bots/{id}/sessiondata")
    public ResponseEntity<List<Map<String, Object>>> getDataTest(@PathVariable("id") Long id) {
        //if user is admin all bots will be retrieved.
        try {
            return new ResponseEntity<>(this.chatbotSessionDataService.getChatbotSessionData(id), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }

    }
}
