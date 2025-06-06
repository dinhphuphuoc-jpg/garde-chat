package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.services.ChatbotSessionDataService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/")
public class SessionDataBotController {
    private final ChatbotSessionDataService chatbotSessionDataService;

    public SessionDataBotController(ChatbotSessionDataService chatbotSessionDataService) {
        this.chatbotSessionDataService = chatbotSessionDataService;
    }


    @GetMapping("/bots/{id}/sessiondata/")
    public ResponseEntity<List<Map<String, Object>>> getDataTest(@PathVariable("id") String id) {
        //if user is admin all bots will be retrieved.
        try {
            return new ResponseEntity<>(this.chatbotSessionDataService.getChatbotSessionData(id), HttpStatus.OK);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }


    @GetMapping(
            value = "/bots/{id}/sessiondata/csv/{filterId}",
            produces = MediaType.APPLICATION_OCTET_STREAM_VALUE

    )
    public ResponseEntity<byte[]> getDataTest(@PathVariable("id") String id, @PathVariable("filterId") String filterId ) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ZipOutputStream zipOut = new ZipOutputStream(baos)) {
                Map<String, String> chatbotSessionsDataMap = chatbotSessionDataService.getChatbotSessionCsvData(id, filterId);
                chatbotSessionsDataMap.forEach((key, dataString) -> {
                    if (dataString == null || dataString.isEmpty() || dataString.isBlank())
                        return;
                    try {
                        String filename = key + ".csv";
                        ZipEntry zipEntry = new ZipEntry(filename);
                        zipOut.putNextEntry(zipEntry);
                        zipOut.write(dataString.getBytes());
                        zipOut.closeEntry();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }

            String filename = "chatbotSessionData_chatbotId_" + id;
            if (!filterId.isEmpty())
                filename += filename + "_filterId_" + filterId;
            filename += ".zip";
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"").body(baos.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (ChatbotException ex) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

}
