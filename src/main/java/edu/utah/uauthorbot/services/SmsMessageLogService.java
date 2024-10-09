package edu.utah.uauthorbot.services;

import com.twilio.rest.api.v2010.account.Message;
import edu.utah.uauthorbot.model.entities.SmsSession;

import java.util.Map;


public interface SmsMessageLogService {
    void addSmsMessageLog(SmsSession smsSession, String twilioPhoneNumber, String userPhoneNumber, String message, Message twilioMessageObj);
    void updateSmsMessageLog(String smsId, String status, String smsDeliveryDate, Object statusCallback);
    void associateSmsSessionWithMessageLog(String messageLogId, SmsSession smsSession);
    void addInboundMessageLog(String messageId, String status, String message, String twilioPhoneNumber, String userPhoneNumber, Object twilioObject);
}
