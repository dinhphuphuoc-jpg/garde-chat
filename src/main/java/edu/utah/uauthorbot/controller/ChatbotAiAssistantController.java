package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;
import edu.utah.uauthorbot.services.AssistantService;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bots")
public class ChatbotAiAssistantController {
    @Autowired
    AssistantService assistantService;

    @Autowired
    ChatbotSessionService chatbotSessionService;

    @GetMapping("/{chatbotId}/ai-assistant")
    public ResponseEntity<List<OpenAiAssistantDescriptor>> getChatbotAiAssistants(@PathVariable("chatbotId") Long id) {
        try {
            return new ResponseEntity<>(assistantService.getAll(id), HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{chatbotId}/ai-assistant/{id}")
    public ResponseEntity<OpenAiAssistantDescriptor> getBot(@PathVariable("chatbotId") Long chatbotId, @PathVariable("id") String id) {
        try {
            return new ResponseEntity<>(assistantService.getById(id, chatbotId, true), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }

    @PostMapping("/{chatbotId}/ai-assistant/")
    public ResponseEntity<String> addAiAssistant(@RequestBody OpenAiAssistantDescriptor chatbotAiAssistantDescriptor, @PathVariable("chatbotId") Long chatbotId) {
        try {
            assistantService.create(chatbotAiAssistantDescriptor, chatbotId);
            return new ResponseEntity<>(chatbotAiAssistantDescriptor.getId(), HttpStatus.CREATED);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_DUPLICATED_LABEL)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{chatbotId}/ai-assistant/{id}")
    public ResponseEntity<String> updateAiAssistant(@RequestBody OpenAiAssistantDescriptor chatbotAiAssistantDescriptor, @PathVariable("chatbotId") Long chatbotId, @PathVariable("id") String id) {
        try {
            assistantService.update(chatbotAiAssistantDescriptor, chatbotId);
            return new ResponseEntity<>(chatbotAiAssistantDescriptor.getId(), HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{chatbotId}/ai-assistant/{id}")
    public ResponseEntity<String> deleteAiAssistant( @PathVariable("chatbotId") Long chatbotId, @PathVariable("id") String assistantId) {
        try {
            assistantService.delete(assistantId, chatbotId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
