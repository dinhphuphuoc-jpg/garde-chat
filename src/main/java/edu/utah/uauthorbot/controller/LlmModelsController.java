package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.LlmModelsDescriptor;
import edu.utah.uauthorbot.services.llm.LlmModelsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/llm-models")
public class LlmModelsController {

    private final LlmModelsService llmModelsService;


    public LlmModelsController( LlmModelsService llmModelsService) {
        this.llmModelsService = llmModelsService;

    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @GetMapping("/")
    public HttpEntity<LlmModelsDescriptor> getLlmModels() {
        try {
            return new ResponseEntity<>(llmModelsService.getLlmModels(), HttpStatus.OK);
        } catch (ChatbotException e) {
            logger.error("Error at getting LLM Models", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/install/{modelName}")
    public HttpEntity<Void> installModel(@PathVariable("modelName") String modelName) {
        try {
            llmModelsService.installModel(modelName);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ChatbotException e) {
            logger.error("Error installing LLM Model " +modelName, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/uninstall/{modelName}")
    public HttpEntity<Void> uninstallModel(@PathVariable("modelName") String modelName) {
        try {
            llmModelsService.uninstallModel(modelName);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (ChatbotException e) {
            logger.error("Error uninstalling LLM Models", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("chatbot-error-message",  e.getChatbotError().getErrorMessage())
                    .build();

        }
    }

}
