package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Language;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bots")
public class AuthorBotController {
    @Autowired
    ChatbotService chatbotService;
    @Autowired
    ChatbotSessionService chatbotSessionService;

    @GetMapping("/")
    public Iterable<Chatbot> getBots() {
        return chatbotService.getChatbots();
    }

    @Value("#{${uauthorbot.supported-languages-map}}")
    private Map<String, String> supportedLanguagesMap;


    @GetMapping("/{id}")
    public Chatbot getBot(@PathVariable("id") Long id) {
        return this.chatbotService.getChatbotById(id);
    }

    @PostMapping("/")
    public ResponseEntity<Long> addBot(@RequestBody Chatbot bot) {
        if (bot.getId() == null) {
            this.chatbotService.createChatbot(bot);
        } else {
            this.chatbotService.updateChatbot(bot);
        }

        return new ResponseEntity<>(bot.getId(), HttpStatus.CREATED);
    }

    //add proxy controllers to load a bot and to train the bot, so the client does not interface with rasa servers directly
    @PostMapping("/{id}/train")
    public ResponseEntity<Map<String, Object>> trainBot(@PathVariable("id") Long id, @RequestBody String rasaModel) {
        try {
        this.chatbotService.trainBot(id, rasaModel);
        return new ResponseEntity<>( HttpStatus.OK);
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }

    @GetMapping("/supported-languages")
    public List<Language> getSupportedLanguages() {
        List<Language> languages = new ArrayList<>();
        this.supportedLanguagesMap.forEach( (k,v) -> languages.add(new Language(k, v)) );
        return languages;
    }

}
