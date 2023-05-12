package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.Language;
import edu.utah.uauthorbot.model.descriptors.ChatbotMediaDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.services.ChatbotMediaService;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bots")
public class ChatbotMediaAuthorController {
    @Autowired
    ChatbotMediaService chatbotMediaService;

    @Autowired
    ChatbotSessionService chatbotSessionService;




    @GetMapping("/{chatbotId}/media")
    public ResponseEntity<List<ChatbotMediaDescriptor>> getChatbotMedias(@PathVariable("chatbotId") Long id) {
        try {
            return new ResponseEntity<>(chatbotMediaService.getAll(id), HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @Value("#{${uauthorbot.supported-languages-map}}")
    private Map<String, String> supportedLanguagesMap;


    @GetMapping("/{chatbotId}/media/{id}")
    public ResponseEntity<ChatbotMediaDescriptor> getBot(@PathVariable("chatbotId") Long chatbotId, @PathVariable("id") String id) {
        return new ResponseEntity<>(chatbotMediaService.getById(id, chatbotId), HttpStatus.OK);
    }

    @PostMapping("/{chatbotId}/media/")
    public ResponseEntity<String> addMedia(@RequestBody ChatbotMediaDescriptor chatbotMediaDescriptor, @PathVariable("chatbotId") Long chatbotId) {
        try {
            chatbotMediaService.create(chatbotMediaDescriptor, chatbotId);
            return new ResponseEntity<>(chatbotMediaDescriptor.getId(), HttpStatus.CREATED);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_MEDIA_DUPLICATED_LABEL)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{chatbotId}/media/{id}")
    public ResponseEntity<String> updateMedia(@RequestBody ChatbotMediaDescriptor chatbotMediaDescriptor, @PathVariable("chatbotId") Long chatbotId, @PathVariable("id") String id) {
        try {
            chatbotMediaService.update(chatbotMediaDescriptor, chatbotId);
            return new ResponseEntity<>(chatbotMediaDescriptor.getId(), HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{chatbotId}/media/{id}")
    public ResponseEntity<String> deleteMedia( @PathVariable("chatbotId") Long chatbotId, @PathVariable("id") String mediaId) {
        try {
            chatbotMediaService.delete(mediaId, chatbotId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

}
