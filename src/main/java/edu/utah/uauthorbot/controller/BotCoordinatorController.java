package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.services.CoordinatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201" })
@RequestMapping("/coordinator")
public class BotCoordinatorController {
    @Autowired
    private CoordinatorService coordinatorService;

    @PostMapping("/registerSession")
    public ResponseEntity<String> registerChatbotSession(@RequestBody RegistrationDescriptor registrationDescriptor) {
        try {
            String chatbotSessionId = this.coordinatorService.registerChatbotSession(registrationDescriptor);
            return new ResponseEntity<>(chatbotSessionId, HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }



    @GetMapping("/launch/{sessionId}")
    public ResponseEntity<String> launchChatbot(@PathVariable String sessionId) {
        try {
            return new ResponseEntity<>(this.coordinatorService.launchChatbotSession(sessionId), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

}
