package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;
import edu.utah.uauthorbot.services.AssistantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bots")
public class ChatbotAiAssistantController {
    private final AssistantService assistantService;

    public ChatbotAiAssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @GetMapping("/{chatbotId}/ai-assistant/")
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

    @PostMapping("/{chatbotId}/ai-assistant/testchat/")
    public ResponseEntity<Map<String, Object>> testChat(@RequestBody Map<String, Object> chatRequestPayload, @PathVariable("chatbotId") Long chatbotId) {

        String model = (String) chatRequestPayload.get("model");
        String instructions = (String) chatRequestPayload.get("instructions");
        String userMessage = (String) chatRequestPayload.get("userMessage");
        String sessionId = (String) chatRequestPayload.get("sessionId");
        List<Map<String, Object>> conversationHistory = (List<Map<String, Object>>) chatRequestPayload.get("conversationHistory");
        List<String> knowledgeFiles = (List<String>) chatRequestPayload.get("knowledgeFiles");


        /**
         * model: this.chatbotAiAssistant.openaiModel,
         *       instructions: this.chatbotAiAssistant.openaiInstructions,
         *       conversationHistory: this.conversation,
         *       knowledgeFiles: this.chatbotAiAssistant.knowledgeReferenceIds,
         *       userMessage: this.userInput,
         */

        try {
            Map<String, Object> returnMap = new HashMap<>();
            String response = assistantService.testChatbotAssistant(knowledgeFiles, userMessage, chatbotId, model, instructions, sessionId );
            returnMap.put("response", response );
            return new ResponseEntity<>(returnMap, HttpStatus.OK);
        } catch (ChatbotException chatbotException) {
            return ControllerUtils.generateErrorResponse(chatbotException);
        } catch (Exception exception) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }


    }


    @PostMapping("/{chatbotId}/ai-assistant/")
    public ResponseEntity<String> addAiAssistant(@RequestBody OpenAiAssistantDescriptor chatbotAiAssistantDescriptor, @PathVariable("chatbotId") Long chatbotId) {
        try {
            assistantService.create(chatbotAiAssistantDescriptor, chatbotId, true);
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
