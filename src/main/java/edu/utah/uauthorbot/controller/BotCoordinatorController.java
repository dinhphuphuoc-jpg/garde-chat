package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotTrainedModel;
import edu.utah.uauthorbot.services.ChatbotService;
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
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/coordinator")
public class BotCoordinatorController {
    @Autowired
    private CoordinatorService coordinatorService;
    @Autowired
    private ChatbotService chatbotService;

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

    @GetMapping("/isAlive")
    public ResponseEntity<Boolean> isAlive() {
        return new ResponseEntity<>(true, HttpStatus.OK);
    }

    @GetMapping("/chatbots")
    public ResponseEntity<List<Map<String, Object>>> listOfChatbots() {
        return new ResponseEntity<>(this.coordinatorService.getChatbotsList(), HttpStatus.OK);
    }


    @GetMapping("/launch/{sessionId}")
    public ResponseEntity<Map<String, Object>> launchChatbot(@PathVariable String sessionId, @RequestParam(required = false) Map<String, String> valuesMap) {
        try {
            String profile = null;
            String initialIntent = null;
            boolean persistSftp = false;
            Map<String, String> slotData = new HashMap<>();

            if (valuesMap != null && !valuesMap.isEmpty()) {
                Iterator<Map.Entry<String, String>> iterator = valuesMap.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, String> entry = iterator.next();
                    if (entry.getKey().equalsIgnoreCase("profile")) {
                        profile = entry.getValue();
                    } else if (entry.getKey().equalsIgnoreCase("initialIntent")) {
                        initialIntent = entry.getValue();
                    } else if (entry.getKey().equalsIgnoreCase("persistSftp")) {
                        persistSftp = Boolean.parseBoolean(entry.getValue());
                    } else {
                        slotData.put(entry.getKey(), entry.getValue());
                    }
                }
            }
            return new ResponseEntity<>(this.coordinatorService.launchChatbotSession(sessionId, profile, initialIntent, persistSftp,slotData), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }

    //not sure if this is the right place for this method
    @GetMapping("/{rasaSecret}/models/{chatbotUrlId}/current")
    public ResponseEntity<byte[]> retrieveChatbotTrainedModelForRasa(@PathVariable String rasaSecret, @PathVariable String chatbotUrlId, HttpServletRequest request) {

        if (!this.rasaSecret.equals(rasaSecret)) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        String hashModelRequest = request.getHeader("if-none-match");
        hashModelRequest = hashModelRequest.replace("\"", "");
        //System.out.println("I got to get the model. Hash is: " + hashModelRequest);
        Long chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
        String currentTrainedHash = this.coordinatorService.getCurrentHashTrainedModel(chatbotId);

        if (hashModelRequest.equals(currentTrainedHash)) {
            ResponseEntity responseEntity = new ResponseEntity(null, HttpStatus.NOT_MODIFIED);
            logger.info("No changes on rasa model for chatbot url id: " + chatbotUrlId);
            return responseEntity;
        } else if (currentTrainedHash != null){
            byte[] trainedModelByteArray = this.coordinatorService.getTrainedModel(chatbotId, currentTrainedHash);
            coordinatorService.markChatbotTrainedModelAsLoadedByRasa(chatbotId, currentTrainedHash);
            final HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add("ETag", currentTrainedHash);
            ResponseEntity responseEntity = new ResponseEntity(trainedModelByteArray, responseHeaders, HttpStatus.OK);
            logger.info("Changes on rasa model detected for chatbot url id: " + chatbotUrlId + ". Delivering updated model to rasa server.");
            return responseEntity;
        }
        return null;//should never reach this point.

    }

    @GetMapping("/chatbot/{chatbotUrlId}/{chatbotSecret}")
    public ResponseEntity<Map<String, Object>> rasaServerStatus(@PathVariable String chatbotUrlId, @PathVariable String chatbotSecret, HttpServletRequest request) {
        try {
            Long chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
            return new ResponseEntity<>(this.coordinatorService.getRasaServerStatus(chatbotId, chatbotSecret), HttpStatus.OK );
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_RASA_SERVER_NOT_OPERATIONAL) {
                return ControllerUtils.generateErrorNotFoundResponse(ex);
            }
            return ControllerUtils.generateNotAuthorizedResponse(ex);
        }

    }

    @GetMapping("/chatbot/{chatbotUrlId}/{chatbotSecret}/session/{sessionId}")
    public ResponseEntity<ChatbotSessionDescriptor> retrieveChatbotSession(@PathVariable String chatbotUrlId, @PathVariable String chatbotSecret, @PathVariable String sessionId, HttpServletRequest request) {
        try {
            Long chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
            return new ResponseEntity<>(this.coordinatorService.getChatbotSessionDescriptor(chatbotId, chatbotSecret, sessionId), HttpStatus.OK );
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    @DeleteMapping("/chatbot/{chatbotId}/{chatbotSecret}/session/{sessionId}")
    public ResponseEntity<Void> finishChatbotSession(@PathVariable Long chatbotId, @PathVariable String chatbotSecret, @PathVariable String sessionId, HttpServletRequest request) {
        try {
            this.coordinatorService.finishChatbotSession(chatbotId, chatbotSecret, sessionId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }
}
