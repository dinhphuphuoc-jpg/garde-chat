package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotMediaDescriptor;
import edu.utah.uauthorbot.services.ChatbotMediaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bots")
public class ChatbotMediaAuthorController {
    private final ChatbotMediaService chatbotMediaService;

    public ChatbotMediaAuthorController(ChatbotMediaService chatbotMediaService) {
        this.chatbotMediaService = chatbotMediaService;
    }


    @GetMapping("/{chatbotId}/media")
    public ResponseEntity<List<ChatbotMediaDescriptor>> getChatbotMedias(@PathVariable("chatbotId") String id) {
        try {
            return new ResponseEntity<>(chatbotMediaService.getAll(id), HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{chatbotId}/media/{id}")
    public ResponseEntity<ChatbotMediaDescriptor> getMediaByBotIdAndMediaId(@PathVariable("chatbotId") String chatbotId, @PathVariable("id") String id) {
        return new ResponseEntity<>(chatbotMediaService.getById(id, chatbotId), HttpStatus.OK);
    }

    @PostMapping("/{chatbotId}/media/")
    public ResponseEntity<String> addMedia(@RequestBody ChatbotMediaDescriptor chatbotMediaDescriptor, @PathVariable("chatbotId") String chatbotId) {
        try {
            chatbotMediaService.create(chatbotMediaDescriptor, chatbotId, true);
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
    public ResponseEntity<String> updateMedia(@RequestBody ChatbotMediaDescriptor chatbotMediaDescriptor, @PathVariable("chatbotId") String chatbotId, @PathVariable("id") String id) {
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
    public ResponseEntity<String> deleteMedia( @PathVariable("chatbotId") String chatbotId, @PathVariable("id") String mediaId) {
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
