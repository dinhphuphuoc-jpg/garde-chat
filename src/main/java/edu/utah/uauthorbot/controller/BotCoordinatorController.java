package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotTrainedModel;
import edu.utah.uauthorbot.services.CoordinatorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/coordinator")
public class BotCoordinatorController {
    @Autowired
    private CoordinatorService coordinatorService;
    @Value("${uauthorbot.coordinator-rasa-secret}")
    private String rasaSecret;

    private Logger logger = LoggerFactory.getLogger(this.getClass());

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
    public ResponseEntity<Map<String, Object>> launchChatbot(@PathVariable String sessionId, @RequestParam(required = false) String profile) {
        try {
            return new ResponseEntity<>(this.coordinatorService.launchChatbotSession(sessionId, profile), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }

    //not sure if this is the right place for this method
    @GetMapping("/{rasaSecret}/models/{chatbotId}/current")
    public ResponseEntity<byte[]> retrieveChatbotTrainedModelForRasa(@PathVariable String rasaSecret, @PathVariable Long chatbotId, HttpServletRequest request) {

        if (!this.rasaSecret.equals(rasaSecret)) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        String hashModelRequest = request.getHeader("if-none-match");
        hashModelRequest = hashModelRequest.replace("\"", "");
        //System.out.println("I got to get the model. Hash is: " + hashModelRequest);

        String currentTrainedHash = this.coordinatorService.getCurrentHashTrainedModel(chatbotId);

        if (hashModelRequest.equals(currentTrainedHash)) {
            ResponseEntity responseEntity = new ResponseEntity(null, HttpStatus.NOT_MODIFIED);
            logger.info("No changes on rasa model for chatbot id: " + chatbotId);
            return responseEntity;
        } else if (currentTrainedHash != null){
            byte[] trainedModelByteArray = this.coordinatorService.getTrainedModel(chatbotId, currentTrainedHash);
            coordinatorService.markChatbotTrainedModelAsLoadedByRasa(chatbotId, currentTrainedHash);
            final HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add("ETag", currentTrainedHash);
            ResponseEntity responseEntity = new ResponseEntity(trainedModelByteArray, responseHeaders, HttpStatus.OK);
            logger.info("Changes on rasa model detected for chatbot id: " + chatbotId + ". Delivering updated model to rasa server.");
            return responseEntity;
        }
        return null;//should never reach this point.

    }
}
