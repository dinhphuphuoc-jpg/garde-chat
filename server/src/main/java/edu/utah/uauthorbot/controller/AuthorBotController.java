package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.ChatbotValidationErrorException;
import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.Language;
import edu.utah.uauthorbot.model.NodeTransition;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotExportImportDescriptor;
import edu.utah.uauthorbot.services.ChatbotCustodianService;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.Serialization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bots")
public class AuthorBotController {
    private final ChatbotService chatbotService;
    private final ChatbotCustodianService chatbotCustodianService;
    private final Serialization serialization;


    public AuthorBotController(ChatbotService chatbotService, ChatbotCustodianService chatbotCustodianService, Serialization serialization) {
        this.chatbotService = chatbotService;
        this.chatbotCustodianService = chatbotCustodianService;
        this.serialization = serialization;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @GetMapping("/")
    public List<ChatbotDescriptor> getBots() {
        //if user is admin all bots will be retrieved.
        return chatbotService.getChatbots();
    }

    @Value("#{${uauthorbot.supported-languages-map}}")
    private Map<String, String> supportedLanguagesMap;


    @GetMapping("/{id}")
    public ResponseEntity<ChatbotDescriptor> getBot(@PathVariable("id") String id) {
        ChatbotDescriptor chatbotDescriptor = null;
        try {
            chatbotDescriptor = this.chatbotService.getChatbotById(id, true);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("chatbot-error-message", ex.getChatbotError().getErrorMessage());
            return new ResponseEntity<>(headers, HttpStatus.NOT_FOUND);
        }
        if (chatbotDescriptor != null)
            chatbotDescriptor.setOpenAiApiKey(null); //we set null so we don't want to disclose the api key to the client.
        return new ResponseEntity<>(chatbotDescriptor, HttpStatus.OK);
    }

    @GetMapping("/{id}/chatNode/{chatNodeUuid}")
    public ResponseEntity<ChatNode> getBotChatNode(@PathVariable("id") String id, @PathVariable("chatNodeUuid") String chatNodeUuid) {
        ChatNode chatNode = null;
        try {
            chatNode = this.chatbotService.getChatbotChatnodeByUuid(id, chatNodeUuid, true);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("chatbot-error-message", ex.getChatbotError().getErrorMessage());
            return new ResponseEntity<>(headers, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(chatNode, HttpStatus.OK);
    }

    @GetMapping("/{id}/nodeTransition/{nodeTransitionId}")
    public ResponseEntity<NodeTransition> getBotNodeTransition(@PathVariable("id") String id, @PathVariable("nodeTransitionId") String nodeTransitionId) {
        NodeTransition nodeTransition = null;
        try {
            nodeTransition = this.chatbotService.getChatbotNodeTransitionById(id, nodeTransitionId, true);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("chatbot-error-message", ex.getChatbotError().getErrorMessage());
            return new ResponseEntity<>(headers, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(nodeTransition, HttpStatus.OK);
    }


    @GetMapping("/{id}/checkin/")
    public ResponseEntity<Map<String, String>> checkinEditBot(@PathVariable("id") String id) {
        try {
            ChatbotDescriptor chatbotDescriptor = this.chatbotService.getChatbotById(id, true);
            this.chatbotCustodianService.checkinChatbotEditing(chatbotDescriptor);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("chatbot-error-message", ex.getChatbotError().getErrorMessage());
            return new ResponseEntity<>(headers, HttpStatus.BAD_REQUEST);
        }
        Map<String, String> map = new HashMap<>();
        map.put("status", "ok");
        return new ResponseEntity<>(map, HttpStatus.OK);
    }

    @GetMapping("/{id}/checkout/")
    public ResponseEntity<Map<String, String>> checkoutEditBot(@PathVariable("id") String id) {
        try {
            ChatbotDescriptor chatbotDescriptor = this.chatbotService.getChatbotById(id, true);
            this.chatbotCustodianService.checkoutChatbotEditing(chatbotDescriptor);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("chatbot-error-message", ex.getChatbotError().getErrorMessage());
            return new ResponseEntity<>(headers, HttpStatus.BAD_REQUEST);
        }
        Map<String, String> map = new HashMap<>();
        map.put("status", "ok");
        return new ResponseEntity<>(map, HttpStatus.OK);
    }


    /**
     * This method retrieves a ChatbotExportImportDescriptor, serializes the content into JSON
     * @param id
     * @return
     * @throws Exception
     */
    @GetMapping(value = "/{id}/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<String> exportBot(@PathVariable("id") String id) throws Exception {
        try {
            ChatbotExportImportDescriptor descriptor = this.chatbotService.generateChatbotExport(id);
            String serializedDescriptor = serialization.serializePojo(descriptor);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + descriptor.getChatbot().getTitle() + ".json\"");


            return ResponseEntity.ok()
                    .headers(headers)
                    .body(serializedDescriptor);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("chatbot-error-message", ex.getChatbotError().getErrorMessage());
            return new ResponseEntity<>(ex.getMessage(), headers, HttpStatus.NOT_FOUND);
        } catch (Exception ex) {
            logger.error("Error occurred while exporting chatbot", ex);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * This method recieves a ChatbotExportImportDescriptor, and sends to the service to import the content
     * @param id
     * @return
     * @throws Exception
     */
    @PutMapping(value = "/{id}/import", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<String> importBot(@PathVariable("id") String id, @RequestBody String chatbotExportImportDescriptorString) throws Exception{

        ChatbotExportImportDescriptor descriptor = null;

        try {
            descriptor = serialization.deserializeFromJson(chatbotExportImportDescriptorString, ChatbotExportImportDescriptor.class);
        } catch (Exception ex) {
            logger.error("Unable to parse import file.", ex);
            return new ResponseEntity<>("Unable to parse the bot content. Possibly incorrect file structure." + ex.getMessage(), HttpStatus.BAD_REQUEST);
        }

        try {
            this.chatbotService.importChatbot(id, descriptor, true);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("chatbot-error-message", ex.getChatbotError().getErrorMessage());
            return new ResponseEntity<>("Unable to import chatbot.", headers, HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }


    @PostMapping("/")
        public ResponseEntity<Map<String, String>> createBot(@RequestBody ChatbotDescriptor bot) {

        try {
            //only admin can create new bots
            String id = this.chatbotService.createChatbot(bot);
            Map<String, String> map = new HashMap<>();
            map.put("id", id);
            return new ResponseEntity<>(map, HttpStatus.CREATED);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("chatbot-error-message", ex.getChatbotError().getErrorMessage());
            return new ResponseEntity<>(headers, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}/header")
    public ResponseEntity<Map<String, String>> updateBotHeader(@PathVariable("id") String chatbotId, @RequestBody ChatbotDescriptor bot) {
        String id = chatbotId;
        try {
            bot.setId(id);
            this.chatbotService.updateChatbotHeader(bot);
            Map<String, String> map = new HashMap<>();
            map.put("id", id);
            return new ResponseEntity<>(map, HttpStatus.OK);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            String errorMessage = ex.getMessage() == null || ex.getMessage().isEmpty() ? ex.getChatbotError().getErrorMessage() : ex.getChatbotError().getErrorMessage() + " - " + ex.getMessage();
            headers.add("chatbot-error-message", errorMessage );
            return new ResponseEntity<>(headers, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, List<String>>> updateBot(@PathVariable("id") String chatbotId, @RequestBody ChatbotDescriptor bot) {
        String id = chatbotId;
        try {
            bot.setId(id);
            this.chatbotService.updateChatbot(bot);
            Map<String, List<String>> map = new HashMap<>();
//            map.put("id", id);
            return new ResponseEntity<>(map, HttpStatus.OK);
        } catch (ChatbotValidationErrorException ex) {
            HttpHeaders headers = new HttpHeaders();
            String errorMessage = "Chatbot validation error(s) found.";
            headers.add("chatbot-error-message", errorMessage );
            return new ResponseEntity<>(ex.getChatbotValidationErrors(), headers,HttpStatus.BAD_REQUEST);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            String errorMessage = ex.getMessage().isEmpty() ? ex.getChatbotError().getErrorMessage() : ex.getChatbotError().getErrorMessage() + " - " + ex.getMessage();
            headers.add("chatbot-error-message", errorMessage );
            return new ResponseEntity<>(headers, HttpStatus.BAD_REQUEST);
        }
    }


    @GetMapping("/supported-languages")
    public List<Language> getSupportedLanguages() {
        List<Language> languages = new ArrayList<>();
        this.supportedLanguagesMap.forEach( (k,v) -> languages.add(new Language(k, v)) );
        return languages;
    }
}
