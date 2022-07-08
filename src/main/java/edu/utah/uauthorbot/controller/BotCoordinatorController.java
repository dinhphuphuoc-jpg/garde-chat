package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.services.CoordinatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201", "http://155.101.208.160:4201", "http://155.101.208.160:4200", "http://emersonu.xgubo.com:8080", "http://emersonu.xgubo.com:4201", "http://emersonu.xgubo.com:4200" })
@RequestMapping("/coordinator")
public class BotCoordinatorController {
    @Autowired
    private CoordinatorService coordinatorService;

    @PostMapping("/registerSession")
    public ResponseEntity<Map<String, Object>> registerChatbotSession(@RequestBody RegistrationDescriptor registrationDescriptor) {
        try {
            Map<String, Object> sessionInfoMap = this.coordinatorService.registerChatbotSession(registrationDescriptor);
            return new ResponseEntity<>(sessionInfoMap, HttpStatus.OK);
        } catch (ChatbotException ex) {
            return generateErrorResponse(ex);
        }
    }

    @GetMapping("/launch/{sessionId}")
    public ResponseEntity<Map<String, Object>> launchChatbot(@PathVariable String sessionId) {
        try {
            return new ResponseEntity<>(this.coordinatorService.launchChatbotSession(sessionId), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return generateErrorResponse(ex);
        }
    }

    private ResponseEntity<Map<String, Object>> generateErrorResponse (ChatbotException chatbotException) {
        Map<String, Object> errorMap = new HashMap<>();
        errorMap.put("errorMessage", chatbotException.getChatbotError().getErrorMessage());
        return new ResponseEntity<>(errorMap, HttpStatus.BAD_REQUEST);
    }

}
