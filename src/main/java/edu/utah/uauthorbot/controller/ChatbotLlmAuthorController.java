package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotLargeLanguageModelDescriptor;
import edu.utah.uauthorbot.services.ChatbotLargeLanguageModelService;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bots")
public class ChatbotLlmAuthorController {
    @Autowired
    ChatbotLargeLanguageModelService chatbotLargeLanguageModelService;

    @Autowired
    ChatbotSessionService chatbotSessionService;




    @GetMapping("/{chatbotId}/llm")
    public ResponseEntity<List<ChatbotLargeLanguageModelDescriptor>> getChatbotLlms(@PathVariable("chatbotId") Long id) {
        try {
            return new ResponseEntity<>(chatbotLargeLanguageModelService.getAll(id), HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @Value("#{${uauthorbot.supported-languages-map}}")
    private Map<String, String> supportedLanguagesMap;


    @GetMapping("/{chatbotId}/llm/{id}")
    public ResponseEntity<ChatbotLargeLanguageModelDescriptor> getBot(@PathVariable("chatbotId") Long chatbotId, @PathVariable("id") String id) {
        return new ResponseEntity<>(chatbotLargeLanguageModelService.getById(id, chatbotId), HttpStatus.OK);
    }

    @PostMapping("/{chatbotId}/llm/")
    public ResponseEntity<String> addLlm(@RequestBody ChatbotLargeLanguageModelDescriptor chatbotLargeLanguageModelDescriptor, @PathVariable("chatbotId") Long chatbotId) {
        try {
            chatbotLargeLanguageModelService.create(chatbotLargeLanguageModelDescriptor, chatbotId);
            return new ResponseEntity<>(chatbotLargeLanguageModelDescriptor.getId(), HttpStatus.CREATED);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_DUPLICATED_LABEL)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{chatbotId}/llm/{id}")
    public ResponseEntity<String> updateLlm(@RequestBody ChatbotLargeLanguageModelDescriptor chatbotLargeLanguageModelDescriptor, @PathVariable("chatbotId") Long chatbotId, @PathVariable("id") String id) {
        try {
            chatbotLargeLanguageModelService.update(chatbotLargeLanguageModelDescriptor, chatbotId);
            return new ResponseEntity<>(chatbotLargeLanguageModelDescriptor.getId(), HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{chatbotId}/llm/{id}")
    public ResponseEntity<String> deleteLlm( @PathVariable("chatbotId") Long chatbotId, @PathVariable("id") String mediaId) {
        try {
            chatbotLargeLanguageModelService.delete(mediaId, chatbotId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

}
