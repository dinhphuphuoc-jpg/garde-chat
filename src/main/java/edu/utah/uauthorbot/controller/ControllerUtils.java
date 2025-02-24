package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ControllerUtils {

    public static ResponseEntity<Map<String, Object>> generateErrorResponse (ChatbotException chatbotException) {
        Map<String, Object> map = new HashMap<>();
        if (chatbotException.getMessage() == null || chatbotException.getMessage().isEmpty()) {
            map.put("errorMessage", chatbotException.getChatbotError().getErrorMessage());
        } else {
            map.put("errorMessage", chatbotException.getMessage());
        }

        return new ResponseEntity<>(map, HttpStatus.BAD_REQUEST);
    }

    public static ResponseEntity<Map<String, Object>> generateErrorResponse (ChatbotException chatbotException, String language) {
        Map<String, Object> map = new HashMap<>();
        Locale locale = new Locale(language);
        map.put("errorMessage", chatbotException.getChatbotError().getLocalizedMessage(locale));
        return new ResponseEntity<>(map, HttpStatus.BAD_REQUEST);
    }


    public static ResponseEntity<Map<String, Object>> generateErrorNotFoundResponse (ChatbotException chatbotException) {
        Map<String, Object> map = new HashMap<>();
        map.put("errorMessage", chatbotException.getChatbotError().getErrorMessage());
        return new ResponseEntity<>(map, HttpStatus.NOT_FOUND);
    }

    public static ResponseEntity<Map<String, Object>> generateNotAuthorizedResponse (ChatbotException chatbotException) {
        Map<String, Object> map = new HashMap<>();
        map.put("errorMessage", chatbotException.getChatbotError().getErrorMessage());
        return new ResponseEntity<>(map, HttpStatus.UNAUTHORIZED);
    }


    public static ResponseEntity<Map<String, Object>> generateSuccessResponse (String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("message", message);
        return new ResponseEntity<>(map, HttpStatus.OK);
    }


//    public static ResponseEntity<String> generateErrorStringResponse (ChatbotException chatbotException) {
//        return ResponseEntity.badRequest().body(chatbotException.getChatbotError().getErrorMessage());
//    }

//    public static ResponseEntity<String> generateSuccessStringResponse (String message) {
//        return ResponseEntity.ok(message);
//    }

}
