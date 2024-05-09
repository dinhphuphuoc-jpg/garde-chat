package edu.utah.uauthorbot.controller;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.MessageContent;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import edu.utah.uauthorbot.services.ConversationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/chat")
public class WebhooksProxyController {
    private final ConversationService conversationService;
    private final ChatbotSessionService chatbotSessionService;

    public WebhooksProxyController(ConversationService conversationService, ChatbotSessionService chatbotSessionService){
        this.conversationService = conversationService;
        this.chatbotSessionService = chatbotSessionService;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @PostMapping("/message")
    @ResponseBody
    public Object mirrorRest(@RequestBody Map<String, Object> body, HttpMethod method, HttpServletRequest request) throws URISyntaxException, ChatbotException
    {
        String chatbotSessionId = (String)body.get("sender");
        String messagePayloadInput = (String)body.get("message");
        String messageLabel = (String)body.get("label");
        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);

        String userAgentHeader = request.getHeader("user-agent");
        boolean isSmsMessaging =  userAgentHeader != null && userAgentHeader.contains("smsMessaging");
        if (isSmsMessaging) {
            chatbotSession.setAllowMappedTransitionInput(true);
            chatbotSession.setOfferMappedTransitionsInputUtterance(true);
        }

        List<MessageContent> processedMessageContent = conversationService.processConversation(messagePayloadInput, messageLabel, chatbotSession);
        if (isSmsMessaging) {
            processedMessageContent = processMessageForSMSMessaging(processedMessageContent);
        }
//
//
//        //send a message via twilio for testing
//        String ACCOUNT_SID = "AC6cdfaad78ff14bd27057c419fe809a67";
//        String AUTH_TOKEN = "e0f985d4ebd39f799add4aca28a2b162";
//        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
//        Message message = Message.creator(
////                new com.twilio.type.PhoneNumber("+18777804236"), /*twilio phone*/
//                new com.twilio.type.PhoneNumber("+18018976429"), /*client phone*/
//                new com.twilio.type.PhoneNumber("+18445576651"), /*twilio phone*/
//                processedMessageContent.get(0).getText()
//                ).create();
//
//        System.out.println("MESSAGE SID: "+message.getSid());
//
        return processedMessageContent;
    }


    /**
     * This methode parses the text of each message content list replaces HTML tags like <br> by %0a and removes all markdown annotations. This way when the phone gets an sms, the text should be clear.
     * @param messageContentList The list of message contents to process.
     * @return The processed list of message contents.
     */
    private List<MessageContent> processMessageForSMSMessaging(List<MessageContent> messageContentList) {
        return messageContentList.stream()
                .map(messageContent -> {
                    String text = messageContent.getText();
                    logger.info("Replacing BR message Original text: " + text);
                    text = text.replaceAll("<br>", "\n");
                    logger.info("Replacing BR message New text: " + text);
                    //     text = text.replaceAll("\\[.*?\\]", "");
                    messageContent.setText(text);
                    return messageContent;
                })
                .collect(Collectors.toList());
    }

}
