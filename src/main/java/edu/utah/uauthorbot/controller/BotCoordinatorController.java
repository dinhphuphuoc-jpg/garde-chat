package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.CoordinatorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final CoordinatorService coordinatorService;
    private final ChatbotService chatbotService;

    public BotCoordinatorController(CoordinatorService coordinatorService, ChatbotService chatbotService) {
        this.coordinatorService = coordinatorService;
        this.chatbotService = chatbotService;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

//    @PostMapping("/registerSession")
//    public ResponseEntity<Map<String, Object>> registerChatbotSession(@RequestBody Map<String, Object> payload) {
//        RegistrationDescriptor registrationDescriptor = new RegistrationDescriptor();
//
//        registrationDescriptor.setChatbotId( payload.containsKey("chatbotId") ? (String) payload.get("chatbotId") : null );
//        registrationDescriptor.setSessionId( payload.containsKey("sessionId") ? (String) payload.get("sessionId") : null );
//        registrationDescriptor.setInitialData( payload.containsKey("initialData") );
//
//
//        try {
//            Map<String, Object> sessionInfoMap = this.coordinatorService.registerChatbotSession(registrationDescriptor);
//            return new ResponseEntity<>(sessionInfoMap, HttpStatus.OK);
//        } catch (ChatbotException ex) {
//            return ControllerUtils.generateErrorResponse(ex);
//        }
//
//    }

    @PostMapping("/registerSession")
    public ResponseEntity<Map<String, Object>> registerChatbotSession(@RequestBody RegistrationDescriptor registrationDescriptor) {
        try {
//            if (!registrationDescriptor.getSmsPhoneNumber().isEmpty()) {
//                registrationDescriptor.setAllowMappedTransitionInput(true);
//                registrationDescriptor.setOfferMappedTransitionsInputUtterance(true);
//            }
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

    @GetMapping("/chatbot/{chatbotUrlId}/{chatbotSecret}")
    public ResponseEntity<Map<String, Object>> chatbotServerStatus(@PathVariable String chatbotUrlId, @PathVariable String chatbotSecret, HttpServletRequest request) {
        Long chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
        if (chatbotId > 0L)
            return new ResponseEntity<>(new HashMap<>(), HttpStatus.OK);
        return ControllerUtils.generateErrorNotFoundResponse(new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST));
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
