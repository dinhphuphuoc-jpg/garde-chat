package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.*;
import edu.utah.uauthorbot.services.ChatbotMediaAccessLogService;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.CoordinatorService;
import edu.utah.uauthorbot.services.VideoViewingEventLogService;
import edu.utah.uauthorbot.services.llm.LlmConversationService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/coordinator")
public class BotCoordinatorController {
    private final CoordinatorService coordinatorService;
    private final ChatbotService chatbotService;
    private final VideoViewingEventLogService videoViewingEventLogService;
    private final ChatbotMediaAccessLogService chatbotMediaAccessLogService;
    private final LlmConversationService llmConversationService;

    public BotCoordinatorController(CoordinatorService coordinatorService, ChatbotService chatbotService, VideoViewingEventLogService videoViewingEventLogService, ChatbotMediaAccessLogService chatbotMediaAccessLogService, LlmConversationService llmConversationService) {
        this.coordinatorService = coordinatorService;
        this.chatbotService = chatbotService;
        this.videoViewingEventLogService = videoViewingEventLogService;
        this.chatbotMediaAccessLogService = chatbotMediaAccessLogService;
        this.llmConversationService = llmConversationService;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @PostMapping("/registerSession")
    public ResponseEntity<Map<String, Object>> registerChatbotSession(@RequestBody RegistrationDescriptor registrationDescriptor) {
        try {
            Map<String, Object> sessionInfoMap = this.coordinatorService.registerChatbotSession(registrationDescriptor);
            return new ResponseEntity<>(sessionInfoMap, HttpStatus.OK);
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }

    @PostMapping("/videoViewingEvent")
    public ResponseEntity<Map<String, Object>> registerChatbotSession(@RequestBody VideoViewingEventLogDescriptor videoViewingEventLogDescriptor) {
        videoViewingEventLogService.create(videoViewingEventLogDescriptor);
        Map<String, Object> returnMap=new HashMap<>();
        returnMap.put("success", true);
        return new ResponseEntity<>(returnMap, HttpStatus.OK);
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
    public ResponseEntity<Map<String, Object>> launchChatbot(@PathVariable("sessionId") String sessionId, @RequestParam(required = false) Map<String, String> valuesMap, HttpServletRequest servletRequest) {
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
            String launchIpAddress = servletRequest.getRemoteAddr();
            return new ResponseEntity<>(this.coordinatorService.launchChatbotSession(sessionId, profile, initialIntent, persistSftp,slotData), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }

    @GetMapping("/chatbot/{chatbotUrlId}")
    public ResponseEntity<Map<String, Object>> chatbotServerStatus(@PathVariable("chatbotUrlId") String chatbotUrlId, @RequestHeader("Chatbot-Secret") String chatbotSecret) {
        String chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
        if (!chatbotId.isEmpty())
            return new ResponseEntity<>(new HashMap<>(), HttpStatus.OK);
        return ControllerUtils.generateErrorNotFoundResponse(new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST));
    }

    @GetMapping("/chatbot/{chatbotUrlId}/session/{sessionId}")
    public ResponseEntity<ChatbotSessionDescriptor> retrieveChatbotSession(@PathVariable("chatbotUrlId") String chatbotUrlId, @RequestHeader("Chatbot-Secret") String chatbotSecret, @PathVariable("sessionId") String sessionId) {
        try {
            String chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
            return new ResponseEntity<>(this.coordinatorService.getChatbotSessionDescriptor(chatbotId, chatbotSecret, sessionId), HttpStatus.OK );
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    @GetMapping(value = "/chatbot/{chatbotUrlId}/mediareport/{name}", produces = "application/json")
    public ResponseEntity<List<Map<String, Object>>> retrieveMediaAccessReport(@PathVariable("chatbotUrlId") String chatbotUrlId, @RequestHeader("Chatbot-Secret") String chatbotSecret, @PathVariable("name") String name, @RequestParam(required = false) Map<String, String> filter) {
        try {
            return new ResponseEntity<>(this.chatbotMediaAccessLogService.getMediaAccessReport(name, chatbotUrlId, chatbotSecret, filter), HttpStatus.OK );
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    @DeleteMapping("/chatbot/{chatbotUrlId}/session/{sessionId}")
    public ResponseEntity<Void> finishChatbotSession(@PathVariable String chatbotUrlId, @RequestHeader("Chatbot-Secret") String chatbotSecret, @PathVariable("sessionId") String sessionId) {
        try {
            String chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
            this.coordinatorService.finishChatbotSession(chatbotId, chatbotSecret, sessionId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * Handles the classification of user text input by interacting with the chatbot server.
     *
     * @param chatbotUrlId the unique URL identifier for the chatbot
     * @param chatbotSecret the secret key associated with the chatbot for authorization
     * @param classificationRequestDescriptor the request body containing the user input text and the categories for classification
     * @return a ResponseEntity containing a map with classification results and HTTP status OK if successful;
     *         otherwise, a ResponseEntity with HTTP status UNAUTHORIZED in case of errors or failed authorization
     */
    @PostMapping("/chatbot/{chatbotUrlId}/classifyTextInput")
    public ResponseEntity<Map<String, Object>> classifyTextInput(@PathVariable("chatbotUrlId") String chatbotUrlId, @RequestHeader("Chatbot-Secret") String chatbotSecret, @RequestBody ClassificationRequestDescriptor classificationRequestDescriptor) {
        try {
            String chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
            if (chatbotId == null)
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId, false);
            if (!chatbotDescriptor.getProperties().getCreateSessionSecret().equals(chatbotSecret)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return new ResponseEntity<>(this.llmConversationService.classifyAndScoreUserTextInput(classificationRequestDescriptor.getText(), classificationRequestDescriptor.getCategories()), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * Handles the detection of data within a chatbot request. Validates the chatbot URL ID and secret,
     * and performs entity detection based on the request payload.
     *
     * @param chatbotUrlId the unique ID associated with the chatbot URL
     * @param chatbotSecret the secret key used to verify the chatbot's identity
     * @param centityDetectionRequestDescriptor the request payload containing data for entity detection
     * @return a {@code ResponseEntity} containing a map with detected data and an HTTP status code
     */
    @PostMapping("/chatbot/{chatbotUrlId}/detectData")
    public ResponseEntity<Map<String, Object>> detectData(@PathVariable("chatbotUrlId") String chatbotUrlId, @RequestHeader("Chatbot-Secret") String chatbotSecret, @RequestBody EntityDetectionRequestDescriptor centityDetectionRequestDescriptor) {
        try {
            String chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
            if (chatbotId == null)
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId, false);
            if (!chatbotDescriptor.getProperties().getCreateSessionSecret().equals(chatbotSecret)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return new ResponseEntity<>(this.llmConversationService.detectDataFromString(centityDetectionRequestDescriptor, chatbotDescriptor), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }


}
