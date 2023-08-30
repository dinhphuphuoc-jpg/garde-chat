package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Language;
import edu.utah.uauthorbot.model.UserDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import edu.utah.uauthorbot.services.UserService;
import net.bytebuddy.asm.Advice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
    public List<ChatbotDescriptor> getBots() {
        //if user is admin all bots will be retrieved.
        return chatbotService.getChatbots();
    }

    @Value("#{${uauthorbot.supported-languages-map}}")
    private Map<String, String> supportedLanguagesMap;


    @GetMapping("/{id}")
    public ResponseEntity<ChatbotDescriptor> getBot(@PathVariable("id") Long id) {
        ChatbotDescriptor chatbotDescriptor = this.chatbotService.getChatbotById(id);
        if (chatbotDescriptor != null)
            chatbotDescriptor.setOpenAiApiKey(null); //we set null so we don't want to disclose the api key to the client.
        return new ResponseEntity<>(chatbotDescriptor, HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<Long> addBot(@RequestBody ChatbotDescriptor bot) {
        try {
            //only admin can create new bots
            if (bot.getId() == null) {
                this.chatbotService.createChatbot(bot);
            } else {
                this.chatbotService.updateChatbot(bot);
            }

            return new ResponseEntity<>(bot.getId(), HttpStatus.CREATED);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.PRECONDITION_FAILED);
        }
    }

    //add proxy controllers to load a bot and to train the bot, so the client does not interface with rasa servers directly
    @PostMapping("/{id}/train")
    public ResponseEntity<Map<String, Object>> trainBot(@PathVariable("id") Long id, @RequestBody String rasaModel, Authentication authentication) {
        //only bot custodian can request to train a bot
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
