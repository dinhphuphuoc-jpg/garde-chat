package edu.utah.uauthorbot.controller;


import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Chatbot;
import edu.utah.uauthorbot.model.ChatbotSession;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201", "http://155.101.208.160:4201", "http://155.101.208.160:4200", "http://emersonu.xgubo.com:8080", "http://emersonu.xgubo.com:4201", "http://emersonu.xgubo.com:4200" })
public class AuthorBotController {
    @Autowired
    ChatbotService chatbotService;
    @Autowired
    ChatbotSessionService chatbotSessionService;


    @GetMapping("/bots/")
    public Iterable<Chatbot> getBots() {
        return chatbotService.getChatbots();
    }

    @GetMapping("/bots/{id}")
    public Chatbot getBot(@PathVariable("id") Long id) {
        return this.chatbotService.getChatbotById(id);
    }

    @PostMapping("/bots/")
    public ResponseEntity<Long> addBot(@RequestBody Chatbot bot) {
        if (bot.getId() == null) {
            this.chatbotService.createChatbot(bot);
        } else {
            this.chatbotService.updateChatbot(bot);
        }

        return new ResponseEntity<>(bot.getId(), HttpStatus.CREATED);
    }

}
