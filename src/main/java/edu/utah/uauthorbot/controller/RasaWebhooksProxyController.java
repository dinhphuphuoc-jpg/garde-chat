package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201", "http://155.101.208.160:4201", "http://155.101.208.160:4200", "http://emersonu.xgubo.com:8080", "http://emersonu.xgubo.com:4201", "http://emersonu.xgubo.com:4200" })
@RequestMapping("/proxy")
public class RasaWebhooksProxyController {
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private ChatbotSessionService chatbotSessionService;

    @PostMapping("/webhooks/rest/webhook")
    @ResponseBody
    public Object mirrorRest(@RequestBody Map<String, Object> body, HttpMethod method, HttpServletRequest request) throws URISyntaxException
    {
        String chatbotSessionId = (String)body.get("sender");
        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);
        String stringUrl = chatbotSession.getChatbot().getRasaServerUrl() + "/webhooks/rest/webhook";

        ResponseEntity<Object>  responseEntity = restTemplate.exchange(stringUrl, method, new HttpEntity<>(body), Object.class);
        return responseEntity.getBody();
    }

}
