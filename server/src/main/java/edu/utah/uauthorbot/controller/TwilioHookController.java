package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.services.Serialization;
import edu.utah.uauthorbot.services.SmsMessageLogService;
import edu.utah.uauthorbot.services.TwilioService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/twilio")
public class TwilioHookController {
    private final TwilioService twilioService;
    private final SmsMessageLogService smsMessageLogService;
    private final Serialization serialization;

    public TwilioHookController(TwilioService twilioService, SmsMessageLogService smsMessageLogService, Serialization serialization){
        this.twilioService = twilioService;
        this.smsMessageLogService = smsMessageLogService;
        this.serialization = serialization;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @PostMapping("/hook")
    @ResponseBody
    public void getTwiML(@RequestParam Map<String, Object> parameters, HttpServletRequest request)
    {
        if (!parameters.containsKey("SmsSid") ||!parameters.containsKey("From") ||!parameters.containsKey("Body") ||!parameters.containsKey("To") ||!parameters.containsKey("SmsStatus") ) {
            logger.error("Inbound message from Twilio is missing parameters.");
            return;
        }
        String messageFromNumber = parameters.get("From").toString();
        String messageContent = parameters.get("Body").toString();
        String twilioPhoneNumber = parameters.get("To").toString();
        String smsId = parameters.get("SmsSid").toString();
        String smsStatus = parameters.get("SmsStatus").toString();

        smsMessageLogService.addInboundMessageLog(smsId, smsStatus, messageContent, twilioPhoneNumber, messageFromNumber, parameters);
        twilioService.processIncomingMessage(smsId, messageFromNumber, twilioPhoneNumber, messageContent, request);


    }

    @PostMapping(value = "/message-status", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    @ResponseBody
    public void callbackReceiver(@RequestParam Map<String, Object> parameters, HttpServletRequest request)
    {
        if (!parameters.containsKey("SmsSid") || !parameters.containsKey("SmsStatus"))
            return;
        String messageId = parameters.get("SmsSid").toString();
        String status = parameters.get("SmsStatus").toString();
        String sDeliveryDate = parameters.containsKey("RawDlrDoneDate") ? parameters.get("RawDlrDoneDate").toString() : null;
        this.smsMessageLogService.updateSmsMessageLog(messageId, status, sDeliveryDate, parameters);
    }



}


