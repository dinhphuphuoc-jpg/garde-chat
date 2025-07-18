package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.ChatbotMessage;
import edu.utah.uauthorbot.model.IMessageContent;
import edu.utah.uauthorbot.model.MessageContent;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import edu.utah.uauthorbot.services.ConversationService;
import edu.utah.uauthorbot.util.Utils;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatbotMessageController {
    private final ConversationService conversationService;
    private final ChatbotSessionService chatbotSessionService;

    public ChatbotMessageController(ConversationService conversationService, ChatbotSessionService chatbotSessionService){
        this.conversationService = conversationService;
        this.chatbotSessionService = chatbotSessionService;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @PostMapping("/message")
    @ResponseBody
    public ResponseEntity<ChatbotMessage> message(@RequestBody Map<String, Object> body, HttpMethod method, HttpServletRequest request) throws URISyntaxException, ChatbotException
    {
        String chatbotSessionId = (String)body.get("sender");
        String messagePayloadInput = (String)body.get("message");
        String messageLabel = (String)body.get("label");
        List<Map<String, Object>> dataSlots = (List<Map<String, Object>>)body.get("data");
        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);

        String userAgentHeader = request.getHeader("user-agent");
        boolean isSmsMessaging =  userAgentHeader != null && userAgentHeader.contains("smsMessaging");
        if (isSmsMessaging) {
            chatbotSession.setAllowMappedTransitionInput(true);
            chatbotSession.setOfferMappedTransitionsInputUtterance(true);
        }

        ChatbotMessage chatbotMessage;
        try {
            chatbotMessage = conversationService.processConversation(messagePayloadInput, messageLabel, chatbotSession, dataSlots);
            if (isSmsMessaging) {
                Utils.processMessageStringForSMSMessaging(chatbotMessage);
            }
        } catch (ChatbotException ex) {
            MessageContent messageContentError = new MessageContent();
            if ("es".equalsIgnoreCase((String) chatbotSession.getDataSlots().get("language"))) {
                Locale spanishLocale = new Locale("es");
                messageContentError.setText(ex.getChatbotError().getLocalizedMessage(spanishLocale));
            } else {
                messageContentError.setText(ex.getChatbotError().getErrorMessage());
            }
            MessageContent messageEnd = new MessageContent();
            messageEnd.setText("/end_chat");

            List<IMessageContent> messageContents = new ArrayList<>();
            messageContents.add(messageContentError);
            messageContents.add(messageEnd);

            logger.info("Error processing message", ex);
            chatbotMessage = new ChatbotMessage();
            chatbotMessage.setMessageContentList(messageContents);
        }
        return new ResponseEntity<>(chatbotMessage, HttpStatus.OK);
    }
}
