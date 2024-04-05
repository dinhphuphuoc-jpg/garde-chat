package edu.utah.uauthorbot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Language;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotExportImportDescriptor;
import edu.utah.uauthorbot.services.ChatbotService;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import edu.utah.uauthorbot.services.Serialization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.header.Header;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/bots")
public class AuthorBotController {
    @Autowired
    ChatbotService chatbotService;
    @Autowired
    ChatbotSessionService chatbotSessionService;
    @Autowired
    Serialization serialization;

    @Autowired
    ObjectMapper objectMapper;

    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @GetMapping("/")
    public List<ChatbotDescriptor> getBots() {
        //if user is admin all bots will be retrieved.
        return chatbotService.getChatbots();
    }

    @Value("#{${uauthorbot.supported-languages-map}}")
    private Map<String, String> supportedLanguagesMap;


    @GetMapping("/{id}")
    public ResponseEntity<ChatbotDescriptor> getBot(@PathVariable("id") Long id) {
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

    /**
     * This method retrieves a ChatbotExportImportDescriptor, serializes the content into JSON
     * @param id
     * @return
     * @throws Exception
     */
    @GetMapping(value = "/{id}/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<String> exportBot(@PathVariable("id") Long id) throws Exception {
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
    public ResponseEntity<String> importBot(@PathVariable("id") Long id, @RequestBody String chatbotExportImportDescriptorString) throws Exception{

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
            return new ResponseEntity<>("Unable import chatbot.", headers, HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }


    @PostMapping("/")
//    public ResponseEntity<Long> addBot(@RequestBody Map<String, Object> bot) throws Exception{
        public ResponseEntity<Long> addBot(@RequestBody ChatbotDescriptor bot) {
//        String sBot = serialization.serializePojo(bot);
//        System.out.println(sBot);
//        ChatbotDescriptor chatbotDescriptor = objectMapper.readValue(sBot, ChatbotDescriptor.class); //serialization.deserializeFromJson(sBot, ChatbotDescriptor.class);
//        System.out.println("sBot done.");
//        return new ResponseEntity<>(25L, HttpStatus.CREATED);

        try {
            //only admin can create new bots
            if (bot.getId() == null) {
                this.chatbotService.createChatbot(bot);
            } else {
                this.chatbotService.updateChatbot(bot);
            }

            return new ResponseEntity<>(bot.getId(), HttpStatus.CREATED);
        } catch (ChatbotException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("chatbot-error-message", ex.getChatbotError().getErrorMessage());
            return new ResponseEntity<>(0L, headers, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/supported-languages")
    public List<Language> getSupportedLanguages() {
        List<Language> languages = new ArrayList<>();
        this.supportedLanguagesMap.forEach( (k,v) -> languages.add(new Language(k, v)) );
        return languages;
    }
}
