package edu.utah.uauthorbot.services;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.security.RequestValidator;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.MessageContent;
import edu.utah.uauthorbot.model.TwilioAccount;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.entities.SmsSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import edu.utah.uauthorbot.repository.SmsSessionRepository;
import edu.utah.uauthorbot.util.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class TwilioServiceImpl implements TwilioService {

    private final SmsSessionRepository smsSessionRepository;
    private final ChatbotSessionRepository chatbotSessionRepository;
    private final ChatbotRepository chatbotRepository;
    private final TaskExecutor taskExecutorSms;
    private final ChatbotSessionService chatbotSessionService;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final CoordinatorService coordinatorService;
    private final ConversationService conversationService;


    public TwilioServiceImpl(
            SmsSessionRepository smsSessionRepository,
            ChatbotSessionRepository chatbotSessionRepository,
            ChatbotRepository chatbotRepository,
            ChatbotSessionService chatbotSessionService,
            @Qualifier("taskExecutorSms")
            TaskExecutor taskExecutorSms,
            ConversationService conversationService,
            CoordinatorService coordinatorService) {
        this.smsSessionRepository = smsSessionRepository;
        this.chatbotSessionRepository = chatbotSessionRepository;
        this.chatbotRepository = chatbotRepository;
        this.chatbotSessionService = chatbotSessionService;
        this.taskExecutorSms = taskExecutorSms;
        this.conversationService = conversationService;
        this.coordinatorService = coordinatorService;
    }


    @Scheduled(cron = "${smsExecutionScheduleCron}")
    @Override
    public List<SmsSession> findTwilioMessagesToSMSLaunch() {
        logger.info("findTwilioMessagesToSMSLaunch running");
        //Find all the chatbots with Twilio config
        List<Chatbot> chatbotsWithTwilio = this.chatbotRepository.findAll()
                .stream()
                .filter(chatbot -> chatbotHasATwilioAccount(chatbot) )
                .collect(Collectors.toList());

        List<ChatbotSession> chatbotSessionsReadyToStart = new ArrayList<>();

        for (Chatbot chatbotWithTwilio : chatbotsWithTwilio) {
            chatbotSessionsReadyToStart.addAll( chatbotSessionRepository.findAllByChatbot(chatbotWithTwilio)
                    .stream()
                    .filter( chatbotSession ->  this.chatbotSessionEligibleToStart(chatbotSession))
                    .collect(Collectors.toList()) );
        }

        //now find all the chatbotSessions that have SmsMessageEntry
        List<SmsSession> smsSessionsToStart = new ArrayList<>();
        for (ChatbotSession chatbotSessionReadyToStart : chatbotSessionsReadyToStart) {
            SmsSession smsSession = this.smsSessionRepository.findByChatbotSession(chatbotSessionReadyToStart).orElse(null);
            if (smsSession == null)
                continue;
            taskExecutorSms.execute(taskSmsMessages(smsSession.getId()));
        }
        return smsSessionsToStart;
    }

    private Runnable taskSmsMessages(String chatbotSessionId) {
        return () -> {
            this.executeSmsMessage(chatbotSessionId);
        };
    }

    @Override
    public void executeSmsMessage(String smsSessionId) {
        logger.info("Executing SmsMessage for session_id: " + smsSessionId);
        try {
            SmsSession smsSession = this.smsSessionRepository.findById(smsSessionId).orElse(null);
            if (smsSession == null) {
                logger.info("Chatbot session not found for sms session_id: " + smsSessionId);
                return;
            }

            ChatbotSession chatbotSession = smsSession.getChatbotSession();
            if (chatbotSession == null) {
                logger.info("Chatbot session not found for session_id: " + smsSessionId);
                return;
            }

            Map<String, Object> launchedSession = coordinatorService.launchSmsSession(chatbotSession.getId());

            //now we sent the process conversation to the initial intent
            String initialIntent = "/" + launchedSession.get("initialIntent").toString();
            String phoneNumber = smsSession.getPhoneNumber();


            List<MessageContent> processedMessageContent = conversationService.processConversation(initialIntent, initialIntent, chatbotSession);
            processedMessageContent = Utils.processMessageStringForSMSMessaging(processedMessageContent);
            sendTwilioTextMessage(processedMessageContent, phoneNumber, chatbotSession.getChatbot());
        } catch (ChatbotException e) {
            logger.error("Executing SMS initial message failed for sms session id " + smsSessionId + ".", e);
        }
    }


    /***
     * This method will identify the session of the chatbot by looking at the twilio phone number and the from phonenumber.
     * If the there are more than one available session that is in progress from phone number for the same twilio phone
     * number (chatbot) the system will use the most recent one.
     *
     * @param fromPhoneNumber
     * @param twilioPhoneNumber
     * @param messageBody
     */
    @Override
    public void processIncomingMessage(final String fromPhoneNumber, final String twilioPhoneNumber, final String messageBody, HttpServletRequest servletRequest) {
        String cleanedPhoneNumber = fromPhoneNumber.startsWith("+1") ? fromPhoneNumber.substring(2) : fromPhoneNumber;
        final List<SmsSession> smsSessions = smsSessionRepository.findAllByPhoneNumber(cleanedPhoneNumber);
        if (smsSessions.isEmpty()) {
            logger.error("No sms session found for phone number: " + fromPhoneNumber);
            //ignore and don't send a reply
            return;
        }

        //filter the smsSessions for the chatbot that has the twilio phone number and get only the most recent one as long as
        //the status of the chatbot session is in progress
        final List<SmsSession> smsSessionsForChatbot = smsSessions.stream()
                .filter(smsSession ->
                        smsSession.getChatbotSession().getChatbot().getTwilioAccount().getPhoneNumber().equals(twilioPhoneNumber.substring(1))
                        && smsSession.getChatbotSession().getStatus() == ChatbotSessionStatus.IN_PROGRESS
                )
                .collect(Collectors.toList());

        //now we get all the chatbot sessions from the smsSessionsForChatbot
        List<ChatbotSession> chatbotSessions = smsSessionsForChatbot.stream()
                .map(SmsSession::getChatbotSession)
                .collect(Collectors.toList());

        //now we get the most recent chatbot session from chatbotSessions
        ChatbotSession mostRecentChatbotSession = chatbotSessions.stream()
                .max(Comparator.comparing(ChatbotSession::getStartTs))
                .orElse(null);

        if (mostRecentChatbotSession == null) {
            logger.error("No chatbot session found for phone number: " + fromPhoneNumber);
            return;
        }

        //here we validate the request from twilio
        String twilioAuthToken =mostRecentChatbotSession.getChatbot().getTwilioAccount().getAuthToken();
        if ( !isRequestValid(servletRequest, twilioAuthToken) ) {
            logger.error("Twilio Server authentication failed. Will not process SMS");
            return;
        }

        try {
            final List<MessageContent> messageContents = conversationService.processConversation(messageBody, messageBody, mostRecentChatbotSession);
            final List<MessageContent> processedMessageContents = Utils.processMessageStringForSMSMessaging(messageContents);
            sendTwilioTextMessage(processedMessageContents, fromPhoneNumber, mostRecentChatbotSession.getChatbot());
        } catch (ChatbotException e) {
            logger.error("Error processing sms chatbot message: " + messageBody + ".", e);
            return;
        }

    }

    private boolean isRequestValid(HttpServletRequest httpRequest, String authToken) {
        String signature = httpRequest.getHeader("X-Twilio-Signature");

        // Validate the signature here. If it's invalid, return false
        String pathAndQueryUrl = getRequestUrlAndQueryString(httpRequest);
        Map<String, String> params = extractPostParams(httpRequest);
        RequestValidator requestValidator = new RequestValidator(authToken);
        boolean isValid = requestValidator.validate(pathAndQueryUrl, params, signature);
        if (!isValid && pathAndQueryUrl.startsWith("http://") ) {
            //now we try to validadte with HTTPS URLs since the bot application may be behind a reverse proxy.
            pathAndQueryUrl=pathAndQueryUrl.replace("http://", "https://");
            isValid = requestValidator.validate(pathAndQueryUrl, params, signature);
        }
        return isValid;
    }

    private List<String> getQueryStringKeys(String queryString) {
        if(queryString == null || queryString.length() == 0) {
            return Collections.emptyList();
        } else {
            return Arrays.stream(queryString.split("&"))
                    .map(pair -> pair.split("=")[0])
                    .collect(Collectors.toList());
        }
    }

    private Map<String, String> extractPostParams(HttpServletRequest request) {
        String queryString = request.getQueryString();
        Map<String, String[]> requestParams = request.getParameterMap();
        List<String> queryStringKeys = getQueryStringKeys(queryString);

        return requestParams.entrySet().stream()
                .filter(e -> !queryStringKeys.contains(e.getKey()))
                .collect(Collectors.toMap(e -> e.getKey(), e -> e.getValue()[0]));
    }

    private String getRequestUrlAndQueryString(HttpServletRequest request) {
        String queryString = request.getQueryString();
        String requestUrl = request.getRequestURL().toString();
        if(queryString != null && !queryString.equals("")) {
            return requestUrl + "?" + queryString;
        }
        return requestUrl;
    }

    private void sendTwilioTextMessage(List<MessageContent> processedMessageContent, String phoneNumber, Chatbot chatbot) {
        if (chatbot.getTwilioAccount() == null) {
            logger.info("Twilio account not found for chatbot id: " + chatbot.getId());
            return;
        }

        TwilioAccount twilioAccount = chatbot.getTwilioAccount();
        Twilio.init(twilioAccount.getAccountSid(), twilioAccount.getAuthToken());

        String textMessageString = buildCombinedString(processedMessageContent);

        Message message = Message.creator(
                        new com.twilio.type.PhoneNumber(phoneNumber),
                        new com.twilio.type.PhoneNumber(twilioAccount.getPhoneNumber()),
                        textMessageString)
                .create();
        //do something with the object message. we may want to keep track of twilio messages ids or other things.
    }

    private String buildCombinedString (List<MessageContent> messageContents) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i=0; i< messageContents.size(); i++) {
            MessageContent messageContent = messageContents.get(i);
            if (i>0)
                stringBuilder.append("\n\n");
            stringBuilder.append(messageContent.getText());
        }
        return stringBuilder.toString();
    }

    private boolean chatbotSessionEligibleToStart(ChatbotSession chatbotSession) {
        if (chatbotSession.getStatus() != ChatbotSessionStatus.CREATED)
            return false;

        if (chatbotSession.getStartBy() == null)
            return true;

        Date currentDate = new Date();
        if (currentDate.after(chatbotSession.getStartBy()) )
            return true;
        else
            return false;
    }

    /**
     * Checks if the given Chatbot has a Twilio account.
     *
     * @param chatbot The Chatbot to be checked.
     * @return {@code true} if the Chatbot has a Twilio account, {@code false} otherwise.
     */
    private boolean chatbotHasATwilioAccount(Chatbot chatbot) {
        return chatbot.getTwilioAccount() != null
                && chatbot.getTwilioAccount().getAccountSid() != null
                && !chatbot.getTwilioAccount().getAccountSid().isEmpty()
                && chatbot.getTwilioAccount().getAuthToken() != null
                && !chatbot.getTwilioAccount().getAuthToken().isEmpty()
                && chatbot.getTwilioAccount().getPhoneNumber() != null
                && !chatbot.getTwilioAccount().getPhoneNumber().isEmpty();
    }


}
