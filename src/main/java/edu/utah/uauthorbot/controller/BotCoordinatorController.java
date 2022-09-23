package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotTrainedModel;
import edu.utah.uauthorbot.services.CoordinatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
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
            return ControllerUtils.generateErrorResponse(ex);
        }
    }

    @GetMapping("/launch/{sessionId}")
    public ResponseEntity<Map<String, Object>> launchChatbot(@PathVariable String sessionId) {
        try {
            return new ResponseEntity<>(this.coordinatorService.launchChatbotSession(sessionId), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }

    @GetMapping("/models/{chatbotId}/current")
    public ResponseEntity<byte[]> retrieveChatbotTrainedModelForRasa(@PathVariable Long chatbotId, HttpServletRequest request) {

        String hashModelRequest = request.getHeader("if-none-match");
        hashModelRequest = hashModelRequest.replace("\"", "");
        System.out.println("I got to get the model. Hash is: " + hashModelRequest);

        String currentTrainedHash = this.coordinatorService.getCurrentHashTrainedModel(chatbotId);

        if (hashModelRequest.equals(currentTrainedHash)) {
            ResponseEntity responseEntity = new ResponseEntity(null, HttpStatus.NOT_MODIFIED);
            return responseEntity;
        } else if (currentTrainedHash != null){
            byte[] trainedModelByteArray = this.coordinatorService.getTrainedModel(chatbotId, currentTrainedHash);
            coordinatorService.markChatbotTrainedModelAsLoadedByRasa(chatbotId, currentTrainedHash);
            final HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add("ETag", currentTrainedHash);
            ResponseEntity responseEntity = new ResponseEntity(trainedModelByteArray, responseHeaders, HttpStatus.OK);
            return responseEntity;
        }
        return null;//should never reach this point.

    }
}
