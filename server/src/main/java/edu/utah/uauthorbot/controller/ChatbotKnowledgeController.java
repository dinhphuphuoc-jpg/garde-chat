package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotKnowledgeDescriptor;
import edu.utah.uauthorbot.services.ChatbotKnowledgeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bots")
public class ChatbotKnowledgeController {
    private final ChatbotKnowledgeService chatbotKnowledgeService;

    @Value("${uauthorbot.llmserver.knowledge-max-content-size-mbytes:2}")
    private long knowledgeMaxContentSizeMBytes;


    public ChatbotKnowledgeController (ChatbotKnowledgeService chatbotKnowledgeService) {
        this.chatbotKnowledgeService = chatbotKnowledgeService;

    }

    @GetMapping("/{chatbotId}/knowledge/")
    public ResponseEntity<List<ChatbotKnowledgeDescriptor>> getChatbotKnowledges(@PathVariable("chatbotId") String id) {
        try {
            return new ResponseEntity<>(chatbotKnowledgeService.getAll(id, false), HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{chatbotId}/knowledge/{id}")
    public ResponseEntity<ChatbotKnowledgeDescriptor> getBot(@PathVariable("chatbotId") String chatbotId, @PathVariable("id") String id) {
        return new ResponseEntity<>(chatbotKnowledgeService.getById(id, chatbotId), HttpStatus.OK);
    }

    @PostMapping("/{chatbotId}/knowledge/")
    public ResponseEntity<String> addKnowledge(@RequestBody ChatbotKnowledgeDescriptor chatbotKnowledgeDescriptor, @PathVariable("chatbotId") String chatbotId) {
        try {
            chatbotKnowledgeService.create(chatbotKnowledgeDescriptor, chatbotId, true);
            return new ResponseEntity<>(chatbotKnowledgeDescriptor.getId(), HttpStatus.CREATED);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_DUPLICATED_LABEL)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{chatbotId}/knowledge/{id}")
    public ResponseEntity<String> updateKnowledge(@RequestBody ChatbotKnowledgeDescriptor chatbotKnowledgeDescriptor, @PathVariable("chatbotId") String chatbotId, @PathVariable("id") String id) {
        try {
            chatbotKnowledgeService.update(chatbotKnowledgeDescriptor, chatbotId);
            return new ResponseEntity<>(chatbotKnowledgeDescriptor.getId(), HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_KNOWLEDGE_CONTENT_TOO_LARGE) {
                String errorMessage = ex.getChatbotError().getErrorMessage() + " Maximum allowed size is " + knowledgeMaxContentSizeMBytes + " MBytes.";
                return new ResponseEntity<>(errorMessage, HttpStatus.NOT_FOUND);
            }
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{chatbotId}/knowledge/{id}")
    public ResponseEntity<String> deleteKnowledge( @PathVariable("chatbotId") String chatbotId, @PathVariable("id") String mediaId) {
        try {
            chatbotKnowledgeService.delete(mediaId, chatbotId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN)
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            else
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
