package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.TwilioAccount;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.SmsSession;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

public interface TwilioService {
    List<SmsSession> findTwilioMessagesToSMSLaunch();
    void executeSmsMessage(String chatbotSessionId);
    void processIncomingMessage(final String smsId, final String fromPhoneNumber, final String twilioPhoneNumber, final String messageBody, HttpServletRequest servletRequest);
}
