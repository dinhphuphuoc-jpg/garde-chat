package edu.utah.uauthorbot.controller;

import com.twilio.twiml.MessagingResponse;
import com.twilio.twiml.messaging.Message;
import edu.utah.uauthorbot.services.ChatbotSessionService;
import edu.utah.uauthorbot.services.ConversationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/twilio")
public class TwilioHookController {
    private final ConversationService conversationService;
    private final ChatbotSessionService chatbotSessionService;

    public TwilioHookController(ConversationService conversationService, ChatbotSessionService chatbotSessionService){
        this.conversationService = conversationService;
        this.chatbotSessionService = chatbotSessionService;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @PostMapping("/hook")
    @ResponseBody
    public String getTwiML(@RequestParam Map<String, Object> parameters)
    {
        System.out.println("Message Received From twilio::::::::::::::::::" +  (parameters.entrySet().size()));
        return new MessagingResponse.Builder().message(
                        new Message.Builder("Thanks for your message").build())
                .build()
                .toXml();
    }
}


//"ToCountry" -> "US"
//"ToState" -> ""
//"SmsMessageSid" -> "SM5534eb6f777a686f9fa01f0540ef5bae"
//"NumMedia" -> "0"
//"ToCity" -> ""
//"FromZip" -> ""
//"SmsSid" -> "SM5534eb6f777a686f9fa01f0540ef5bae"
//"FromState" -> ""
//"SmsStatus" -> "received"
//"FromCity" -> ""
//"Body" -> "how are you doing today my friend. Friday"
//"FromCountry" -> "US"
//"To" -> "+18445576651"
//"ToZip" -> ""
//"NumSegments" -> "1"
//"MessageSid" -> "SM5534eb6f777a686f9fa01f0540ef5bae"
//"AccountSid" -> "AC6cdfaad78ff14bd27057c419fe809a67"
//"From" -> "+18777804236"
//"ApiVersion" -> "2010-04-01"





//"ToCountry" -> "US"
//"ToState" -> ""
//"SmsMessageSid" -> "SMcd19a935363e3dcb0bb661eac8a486dd"
//"NumMedia" -> "0"
//"ToCity" -> ""
//"FromZip" -> ""
//"SmsSid" -> "SMcd19a935363e3dcb0bb661eac8a486dd"
//"FromState" -> ""
//"SmsStatus" -> "received"
//"FromCity" -> ""
//"Body" -> "Sei nao... que loko isso."
//"FromCountry" -> "US"
//"To" -> "+18445576651"
//"ToZip" -> ""
//"NumSegments" -> "1"
//"MessageSid" -> "SMcd19a935363e3dcb0bb661eac8a486dd"
//"AccountSid" -> "AC6cdfaad78ff14bd27057c419fe809a67"
//"From" -> "+18777804236"
//"ApiVersion" -> "2010-04-01"