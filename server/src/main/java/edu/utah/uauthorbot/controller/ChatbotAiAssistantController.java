package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.LlmResponse;
import edu.utah.uauthorbot.model.descriptors.AiAssistantChatHxDescriptor;
import edu.utah.uauthorbot.model.descriptors.AiAssistantDescriptor;
import edu.utah.uauthorbot.services.AssistantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public ChatbotAiAssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @GetMapping("/{chatbotId}/ai-assistant/")
    public ResponseEntity<List<AiAssistantDescriptor>> getChatbotAiAssistants(@PathVariable("chatbotId") String id) {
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
    public ResponseEntity<AiAssistantDescriptor> getBot(@PathVariable("chatbotId") String chatbotId, @PathVariable("id") String id) {
        try {
            return new ResponseEntity<>(assistantService.getById(id, chatbotId, true), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }

    @PostMapping("/{chatbotId}/ai-assistant/testchat/")
    public ResponseEntity<Map<String, Object>> testChat(@RequestBody Map<String, Object> chatRequestPayload, @PathVariable("chatbotId") String chatbotId) {

        String llmConfigName = (String) chatRequestPayload.get("llmConfigName");
        String instructions = (String) chatRequestPayload.get("instructions");
        String userMessage = (String) chatRequestPayload.get("userMessage");
        String sessionId = (String) chatRequestPayload.get("sessionId");
        Double temperature = getDoubleValue(chatRequestPayload.get("temperature")); ;
        Double topP = getDoubleValue(chatRequestPayload.get("topP")); ;
        Integer maxHistoryMessages = (Integer) chatRequestPayload.get("maxMessagesHx");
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
            LlmResponse response = assistantService.testChatbotAssistant(knowledgeFiles, userMessage, chatbotId, llmConfigName, instructions, sessionId, temperature, topP, maxHistoryMessages );
            returnMap.put("response", response.getResponse() );
            returnMap.put("responseTimeMillis", response.getResponseTimeMs());
            returnMap.put("inputTokenCount", response.getInputTokenCount() );
            returnMap.put("outputTokenCount", response.getOutputTokenCount());

            return new ResponseEntity<>(returnMap, HttpStatus.OK);
        } catch (ChatbotException chatbotException) {
            return ControllerUtils.generateErrorResponse(chatbotException);
        } catch (Exception exception) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    private Double getDoubleValue(Object objValue) {
        Double returnValue = null;

        if (objValue != null) {
            if (objValue instanceof Number) {
                returnValue  = ((Number) objValue).doubleValue(); // Directly convert if it's a number
            } else if (objValue instanceof String) {
                try {
                    returnValue = Double.parseDouble((String) objValue); // Try parsing if it's a String
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid Double value for topP: " + objValue, e);
                }
            } else {
                throw new IllegalArgumentException("Unexpected type for Double value: " + objValue.getClass().getName());
            }
        }
        return returnValue;
    }


    @PostMapping("/{chatbotId}/ai-assistant/")
    public ResponseEntity<String> addAiAssistant(@RequestBody AiAssistantDescriptor chatbotAiAssistantDescriptor, @PathVariable("chatbotId") String chatbotId) {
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
    public ResponseEntity<String> updateAiAssistant(@RequestBody AiAssistantDescriptor chatbotAiAssistantDescriptor, @PathVariable("chatbotId") String chatbotId, @PathVariable("id") String id) {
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

    @GetMapping("/{chatbotId}/ai-assistant/{assistantId}/sessions")
    public ResponseEntity<Object> retrieveSessionsWithAiAssistantChat(@PathVariable("chatbotId") String chatbotId, @PathVariable("assistantId") String assistantId) {
        try {
            AiAssistantChatHxDescriptor aiAssistantChatHxDescriptor = assistantService.fetchChatbotSessionsWithAssistant(chatbotId, assistantId);
            return new ResponseEntity<>(aiAssistantChatHxDescriptor, HttpStatus.OK);
        } catch (ChatbotException ex) {
            if (ex.getChatbotError() == ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN) {
                logger.error("User is not a chatbot custodian", ex);
                return new ResponseEntity<>(ex.getChatbotError().getErrorMessage(), HttpStatus.FORBIDDEN);
            }
            else {
                logger.error("Error occurred while retrieving sessions with assistant", ex);
                return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
            }
        }
    }


    @DeleteMapping("/{chatbotId}/ai-assistant/{id}")
    public ResponseEntity<String> deleteAiAssistant( @PathVariable("chatbotId") String chatbotId, @PathVariable("id") String assistantId) {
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
