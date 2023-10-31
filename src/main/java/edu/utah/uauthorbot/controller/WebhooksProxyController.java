package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import edu.utah.uauthorbot.services.ConversationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.net.URISyntaxException;
import java.util.Map;

@RestController
@RequestMapping("/proxy")
public class WebhooksProxyController {
    @Autowired
    private ConversationService conversationService;
    @Autowired
    private ChatbotSessionService chatbotSessionService;

    @PostMapping("/webhooks/rest/webhook")
    @ResponseBody
    public Object mirrorRest(@RequestBody Map<String, Object> body, HttpMethod method, HttpServletRequest request) throws URISyntaxException, ChatbotException
    {
        String chatbotSessionId = (String)body.get("sender");
        String messagePayloadInput = (String)body.get("message");
        String messageLabel = (String)body.get("label");
        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);

        return conversationService.processConversation(messagePayloadInput, messageLabel, chatbotSession);
    }

}
