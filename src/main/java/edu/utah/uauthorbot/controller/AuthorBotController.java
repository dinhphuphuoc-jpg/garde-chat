package edu.utah.uauthorbot.controller;


import edu.utah.uauthorbot.model.Chatbot;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.services.RasaBuilder;
import edu.utah.uauthorbot.services.Serialization;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class AuthorBotController {
    @Autowired
    ChatbotRepository chatbotRepository;
    @Autowired
    RasaBuilder rasaBuilder;
    @Autowired
    Serialization serialization;


    @GetMapping("/bots/")
    public Iterable<Chatbot> getBots() {
        Iterable<Chatbot> bots = chatbotRepository.findAll();

        bots.forEach( bot -> {
            if (bot.getPropertiesJson() != null && bot.getPropertiesJson().length() > 0 ) {
                bot.setProperties( serialization.deserializeProperties(bot.getPropertiesJson()) );
            }
        } );
        return bots;
    }

    @GetMapping("/bots/{id}")
    public Chatbot getBot(@PathVariable("id") Long id) {
        return chatbotRepository.findById(id).get();
    }

//    @PutMapping("/bots/{id}")
//    public HttpStatus updateBot(@RequestBody Chatbot bot){
//        chatbotRepository.save(bot);
//        return HttpStatus.CREATED;
//    }

    @PostMapping("/bots/")
    public ResponseEntity<Long> addBot(@RequestBody Chatbot bot) {
        bot.setPropertiesJson(serialization.serializeProperties(bot.getProperties()));

        if (bot.getId() != null) {
            Optional<Chatbot> optionalChatbot = chatbotRepository.findById(bot.getId());
            if (optionalChatbot.isPresent()) {
                Chatbot existingBot = optionalChatbot.get();
                existingBot.setTitle(bot.getTitle());
                existingBot.setContent(bot.getContent());

                chatbotRepository.save(bot);
//                rasaBuilder.buildRasaFiles(bot.getChatNodes(), bot.getNodeTransitions());
                return new ResponseEntity<>(bot.getId(), HttpStatus.CREATED);
            }
        }
        chatbotRepository.save(bot);
        return new ResponseEntity<>(bot.getId(), HttpStatus.CREATED);
    }



}
