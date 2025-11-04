package edu.utah.uauthorbot.services;

import com.twilio.rest.api.v2010.account.Message;
import edu.utah.uauthorbot.model.entities.SmsMessageLog;
import edu.utah.uauthorbot.model.entities.SmsSession;
import edu.utah.uauthorbot.repository.SmsMessageLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class SmsMessageLogService {
    private final SmsMessageLogRepository smsMessageLogRepository;
    private final SimpleDateFormat twilioDateFormat;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public SmsMessageLogService(
            SmsMessageLogRepository smsMessageLogRepository
    ) {
        this.smsMessageLogRepository = smsMessageLogRepository;
        twilioDateFormat = new SimpleDateFormat("yyMMddHHmm");
    }


    
    public void addSmsMessageLog(SmsSession smsSession, String twilioPhoneNumber, String userPhoneNumber, String message, Message twilioMessageObj) {
        SmsMessageLog smsMessageLog = new SmsMessageLog();
        smsMessageLog.setId(twilioMessageObj.getSid());
        smsMessageLog.setDirection(twilioMessageObj.getDirection().toString());
        smsMessageLog.setCreateTs(new Date());
        smsMessageLog.setResolvedSmsSession(smsSession);
        smsMessageLog.setMessage(message);
        smsMessageLog.setTwilioPhoneNumber(smsSession.getChatbotSession().getChatbot().getTwilioAccount().getPhoneNumber());
        smsMessageLog.setTwilioObject(twilioMessageObj);
        smsMessageLog.setUserPhoneNumber(smsSession.getPhoneNumber());
        smsMessageLog.setDeliveryStatus(twilioMessageObj.getStatus().toString());
        smsMessageLogRepository.save(smsMessageLog);
    }

    
    public void addInboundMessageLog(String messageId, String status, String message, String twilioPhoneNumber, String userPhoneNumber, Object twilioObject) {
        SmsMessageLog smsMessageLog = new SmsMessageLog();
        smsMessageLog.setId(messageId);
        smsMessageLog.setDirection(status);
        smsMessageLog.setCreateTs(new Date());
        smsMessageLog.setMessage(message);
        smsMessageLog.setTwilioPhoneNumber(twilioPhoneNumber);
        smsMessageLog.setTwilioObject(twilioObject);
        smsMessageLog.setUserPhoneNumber(userPhoneNumber);
        smsMessageLogRepository.save(smsMessageLog);
    }

    
    public void associateSmsSessionWithMessageLog(String messageLogId, SmsSession smsSession) {
        SmsMessageLog smsMessageLog = smsMessageLogRepository.findById(messageLogId).orElse(null);
        if (smsMessageLog == null) return;
        smsMessageLog.setResolvedSmsSession(smsSession);
        smsMessageLogRepository.save(smsMessageLog);

    }





        
    public void updateSmsMessageLog(String smsId, String status, String smsDeliveryDate, Object statusCallback) {
        SmsMessageLog smsMessageLog = this.smsMessageLogRepository.findById(smsId).orElse(null);
        if (smsMessageLog == null) return;

        smsMessageLog.setDeliveryStatus(status);
        if (smsDeliveryDate != null) {
            try {
                smsMessageLog.setDeliveredTs(twilioDateFormat.parse(smsDeliveryDate));
            } catch (ParseException e) {
                logger.error("Error parsing twilio delivery date {}.", smsDeliveryDate, e);
            }
        }
        smsMessageLog.setTwilioStatusObject(statusCallback);
        smsMessageLogRepository.save(smsMessageLog);
    }
}
