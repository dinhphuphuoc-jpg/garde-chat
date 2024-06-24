package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.entities.SmsSession;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface TwilioService {
    List<SmsSession> findTwilioMessagesToSMSLaunch();
    void executeSmsMessage(String chatbotSessionId);
    void processIncomingMessage(final String fromPhoneNumber, final String twilioPhoneNumber, final String messageBody, HttpServletRequest servletRequest);
}
