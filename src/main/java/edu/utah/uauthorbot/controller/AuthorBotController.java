package edu.utah.uauthorbot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Language;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.openai.chatgpt.OpenAiThread;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import edu.utah.uauthorbot.services.Serialization;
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
    @Autowired
    Serialization serialization;

    @Autowired
    ObjectMapper objectMapper;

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
//    public ResponseEntity<Long> addBot(@RequestBody Map<String, Object> bot) throws Exception{
        public ResponseEntity<Long> addBot(@RequestBody ChatbotDescriptor bot) {
//        String sBot = serialization.serializePojo(bot);
//        System.out.println(sBot);
//        ChatbotDescriptor chatbotDescriptor = objectMapper.readValue(sBot, ChatbotDescriptor.class); //serialization.deserializeFromJson(sBot, ChatbotDescriptor.class);
//        System.out.println("sBot done.");
//        return new ResponseEntity<>(25L, HttpStatus.CREATED);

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

    @GetMapping("/supported-languages")
    public List<Language> getSupportedLanguages() {
        List<Language> languages = new ArrayList<>();
        this.supportedLanguagesMap.forEach( (k,v) -> languages.add(new Language(k, v)) );
        return languages;
    }
}
