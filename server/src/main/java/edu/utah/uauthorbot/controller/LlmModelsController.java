package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.LlmModel;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.LlmModelsDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.llm.LlmModelsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/llm-models")
public class LlmModelsController {

    private final LlmModelsService llmModelsService;
    private final ChatbotRepository chatbotRepository;


    @Value("#{${uauthorbot.llmserver.openai.supported-models-map}}")
    private Map<String, String> openAiSupportedModelsMap;


    public LlmModelsController(LlmModelsService llmModelsService, ChatbotRepository chatbotRepository) {
        this.llmModelsService = llmModelsService;
        this.chatbotRepository = chatbotRepository;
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

    @GetMapping("/{chatbotId}")
    public HttpEntity<LlmModelsDescriptor> getLlmModelsPerChatbot(@PathVariable("chatbotId") String chatbotId) {
        try {
            Chatbot chatbot = chatbotRepository.findById(chatbotId).orElse(null);
            if (chatbot == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            LlmModelsDescriptor llmModelsDescriptor = llmModelsService.getLlmModels();

            if (chatbot.getOpenAiApiKey() != null && !chatbot.getOpenAiApiKey().isEmpty() && !chatbot.getOpenAiApiKey().isBlank()) {
                this.openAiSupportedModelsMap.forEach( (modelKey, modelName) -> {
                    LlmModel llmModel = new LlmModel();
                    llmModel.setModel("openai-"+modelKey);
                    llmModel.setName("(OpenAi) " + modelName);
                    llmModelsDescriptor.getModels().add(llmModel);
                });
            }

            return new ResponseEntity<>(llmModelsDescriptor, HttpStatus.OK);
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
