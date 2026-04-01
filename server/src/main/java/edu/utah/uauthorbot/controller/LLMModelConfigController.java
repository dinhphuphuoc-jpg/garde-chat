package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.LLMModelConfigDescriptor;
import edu.utah.uauthorbot.services.LLMModelConfigService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/llmconfig")
public class LLMModelConfigController {
    private final LLMModelConfigService llmModelConfigService;

    public LLMModelConfigController(LLMModelConfigService llmModelConfigService) {
        this.llmModelConfigService = llmModelConfigService;
    }

    @GetMapping("/")
    public ResponseEntity<List<LLMModelConfigDescriptor>> getAll() {
        try {
            return new ResponseEntity<>(llmModelConfigService.getAll(), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<LLMModelConfigDescriptor> getById(@PathVariable("id") String id) {
        try {
            LLMModelConfigDescriptor descriptor = llmModelConfigService.getById(id, true);
            if (descriptor == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(descriptor, HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/")
    public ResponseEntity<String> add(@RequestBody LLMModelConfigDescriptor llmModelConfigDescriptor) {
        try {
            llmModelConfigService.create(llmModelConfigDescriptor);
            return new ResponseEntity<>(llmModelConfigDescriptor.getId(), HttpStatus.CREATED);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_CREATE_CHATBOT
                    || ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_MANAGE_LLM_CONFIGS) {
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            }
            return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable("id") String id, @RequestBody LLMModelConfigDescriptor llmModelConfigDescriptor) {
        try {
            llmModelConfigDescriptor.setId(id);
            llmModelConfigService.update(llmModelConfigDescriptor);
            return new ResponseEntity<>(id, HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_CREATE_CHATBOT
                    || ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_MANAGE_LLM_CONFIGS) {
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            }
            return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteById(@PathVariable("id") String id) {
        try {
            llmModelConfigService.delete(id);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_CREATE_CHATBOT
                    || ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_MANAGE_LLM_CONFIGS) {
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            }
            return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
