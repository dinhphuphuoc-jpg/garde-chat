package edu.utah.uauthorbot.services;

import com.twilio.Twilio;
import com.twilio.rest.lookups.v2.PhoneNumber;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.RedcapAccount;
import edu.utah.uauthorbot.model.TwilioAccount;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.entities.SmsSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.model.enums.SmsSessionStatus;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import edu.utah.uauthorbot.repository.SmsSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CoordinatorServiceImpl implements CoordinatorService {
    private final ChatbotSessionService chatbotSessionService;
    private final CallbackService callbackService;
    private final SftpService sftpService;
    private final ChatbotService chatbotService;
    private final ChatbotRepository chatbotRepository;
    private final SmsSessionRepository smsSessionRepository;
    private final DescriptorService descriptorService;
    private final RedcapService redcapService;
    private final ChatbotSessionRepository chatbotSessionRepository;
    private final VideoViewingEventLogService videoViewingEventLogService;
    private static final String REDCAPRECORDID = "redcapRecordId";

    @Value("${uauthorbot.default-chatbot-display-name}")
    private String defaultChatbotDisplayName;
    @Value("${uauthorbot.default-chatbot-read-delay-characters-per-second}")
    private Integer defaultReadDelayCharactersPerSecond;
    @Value("${uauthorbot.default-user-display-name}")
    private String defaultUserDisplayName;
    @Value("${uauthorbot.default-chatbot-display-avatar}")
    private String defaultChatbotDisplayAvatar;
    @Value("${uauthorbot.default-user-display-avatar}")
    private String defaultUserDisplayAvatar;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    public CoordinatorServiceImpl(
            ChatbotSessionService chatbotSessionService,
            CallbackService callbackService,
            SftpService sftpService,
            ChatbotService chatbotService,
            RedcapService redcapService,
            ChatbotRepository chatbotRepository,
            ChatbotSessionRepository chatbotSessionRepository,
            SmsSessionRepository smsSessionRepository,
            DescriptorService descriptorService, VideoViewingEventLogService videoViewingEventLogService) {
        this.chatbotSessionService = chatbotSessionService;
        this.callbackService = callbackService;
        this.sftpService = sftpService;
        this.chatbotService = chatbotService;
        this.chatbotRepository = chatbotRepository;
        this.smsSessionRepository = smsSessionRepository;
        this.redcapService = redcapService;
        this.descriptorService = descriptorService;
        this.chatbotSessionRepository = chatbotSessionRepository;
        this.videoViewingEventLogService = videoViewingEventLogService;
    }


    /***
     * This service retrieves a list of all the chatbots in the system.
     * @return Chatbot's list that contains id and title
     * @throws ChatbotException
     */
    @Override
    public List<Map<String, Object>> getChatbotsList() {
        List<Map<String, Object>> mapList = new ArrayList<>();
        Iterable<Chatbot> bots = chatbotRepository.findAll();

        bots.forEach( bot -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", bot.getId());
            map.put("title", bot.getTitle());
            map.put("urlId", bot.getUrlId());
            /*We can add more properties here if needed*/
            mapList.add(map);
        } );
        return mapList;
    }

    @Override
    public ChatbotSessionDescriptor getChatbotSessionDescriptor(Long chatbotId, String chatbotSessionSecret, String chatbotSessionId) throws ChatbotException {
        Chatbot chatbot = this.getChatbotValidatingSecret(chatbotId, chatbotSessionSecret);
        ChatbotSession chatbotSession = this.chatbotSessionService.getById(chatbotSessionId);
        if (chatbotSession.getChatbot().getId() != chatbot.getId()) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);
        }
        return this.chatbotSessionService.buildChatbotSessionDescriptor(chatbotSession);
    }

    @Override
    public void finishChatbotSession(Long chatbotId, String chatbotSessionSecret, String chatbotSessionId) throws ChatbotException {
        Chatbot chatbot = this.getChatbotValidatingSecret(chatbotId, chatbotSessionSecret);
        ChatbotSession chatbotSession = this.chatbotSessionService.getById(chatbotSessionId);
        if (chatbotSession.getChatbot().getId() != chatbot.getId()) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);
        }
        this.chatbotSessionService.finishSession(chatbotSession.getId(), ChatbotSessionStatusReason.FINISHED_BY_SYSTEM_REQUEST);
    }


    private Chatbot getChatbotValidatingSecret(Long chatbotId, String chatbotSessionSecret) throws ChatbotException{
        ChatbotDescriptor chatbotDescriptor = this.chatbotService.getChatbotById(chatbotId, false);

        if (!chatbotDescriptor.getProperties().getCreateSessionSecret().equals(chatbotSessionSecret)) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECRET_INVALID);
        }
        return descriptorService.buildChatbot(chatbotDescriptor);
    }


    @Override
    public Map<String, Object> launchSmsSession(String sessionId) throws ChatbotException {
        ChatbotSession chatbotSession = this.chatbotSessionService.getById(sessionId);
        if (chatbotSession == null)
            return null;
        if (chatbotSession.getStatus() != ChatbotSessionStatus.CREATED)
            return null;

        //make sure the session does accept mapped transitions.
        chatbotSession.setAllowMappedTransitionInput(true);
        chatbotSession.setOfferMappedTransitionsInputUtterance(true);
        this.chatbotSessionRepository.save(chatbotSession);

        return launchChatbotSession(sessionId, null, null, false, null);
    }


    /***
         * @param chatbotSessionId
         * @param profile: the profile parameter is only necessary when launching an anonymous session, otherwhise not necessary
         * @return
         * @throws ChatbotException if the chatbot session ID is not present or if it has already finished
         *                          or if for any other motive the chatbot can't be initiated (e.g. outside the time window)
         */
    @Override
    public Map<String, Object> launchChatbotSession(String chatbotSessionId, String profile, String initialIntent, boolean sftpPersist, Map<String, String> slotData) throws ChatbotException {
        ChatbotSession chatbotSession = null;

        //check if this chatbot session will be anonymous or a redcap session, basically a redcap session is anonymous session that contains a parameter redcapRecordId
        if (chatbotSessionId.startsWith("chatbot-")) {
            Long chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotSessionId.substring(8));
            ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId, false);

            //first is to identify if this is a anonymous session, a anomymou session does not include redcapRecordId
            if (slotData == null || slotData.isEmpty() || !slotData.containsKey(REDCAPRECORDID)) {
                //here we register an anonymous session on the fly
                chatbotSession = this.chatbotSessionService.createAnonymousSession(chatbotId, profile, initialIntent, sftpPersist, slotData);
            } else if (slotData != null && slotData.containsKey(REDCAPRECORDID)) {
                String redcapRecordId = slotData.get(REDCAPRECORDID);
                slotData.remove(REDCAPRECORDID);
                chatbotSession = getOrCreateRedcapChatbotSession(chatbotDescriptor, slotData, profile, initialIntent, sftpPersist, redcapRecordId );
//                RedcapAccount redcapAccount = chatbotDescriptor.getRedcapAccount();
//
//                //now we need to know what kind of cardinality we are having for the redcap tied session with the chatbot
//                String redcapRecordId = slotData.get("redcapRecordId");
//                ChatbotSession existingActiveChatbotSession = chatbotSessionService.findNonClosedSessionBasedOnRedcapRecordId(chatbotId, redcapRecordId);
//
//
//                if (redcapAccount.getSessionCardinalityType() == RedcapSessionCardinalityType.UNIQUE)
//                if (existingActiveChatbotSession == null)
//                    //here we register an anonymous session on the fly
//                    chatbotSession = this.chatbotSessionService.createAnonymousSession(chatbotId, profile, initialIntent, sftpPersist, slotData);
            }

        } else {
            chatbotSession = chatbotSessionService.getById(chatbotSessionId);
        }

        Map<String, Object> map = new HashMap<>();
        if (chatbotSession == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);

        if (chatbotSession.getStatus() == ChatbotSessionStatus.CLOSED) {
            if ("es".equalsIgnoreCase((String)chatbotSession.getDataSlots().get("language"))) {
                Locale locale = new Locale("es");
                throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_CLOSED, ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_CLOSED.getLocalizedMessage(locale));
            }

            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_CLOSED);
        }

        map.put("sessionId", chatbotSession.getId());
        map.put("chatbotDisplayName", computeChatbotDisplayName(chatbotSession));
        map.put("userDisplayName", computeUserDisplayName(chatbotSession));
        map.put("chatbotDisplayAvatar", computeChatbotDisplayAvatar(chatbotSession));
        map.put("userDisplayAvatar", computeUserDisplayAvatar(chatbotSession));
        map.put("profile", chatbotSession.getProfile());

        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotSession.getChatbot() );

        map.put("botTypingCharactersPerSecond", chatbotDescriptor.getProperties().getBotTypingCharactersPerSecond());
        map.put("readDelayCharactersPerSecond", chatbotDescriptor.getProperties().getReadDelayCharactersPerSecond() != null ? chatbotDescriptor.getProperties().getReadDelayCharactersPerSecond() : defaultReadDelayCharactersPerSecond);
        map.put("label", chatbotSession.getLabel());
        if (slotData != null && slotData.containsKey("language")) {
            map.put("language", slotData.get("language"));
        } else if (chatbotSession.getDataSlots() != null && chatbotSession.getDataSlots().containsKey("language") && !chatbotSession.getDataSlots().get("language").toString().isBlank() ) {
            map.put("language", chatbotSession.getDataSlots().get("language"));
        }

        if (chatbotSession.getStatus() == ChatbotSessionStatus.IN_PROGRESS) {//here we will resume the chat
            map.put("transcript", chatbotSession.getTranscript());
            return map;
        }
        map.put("initialIntent", chatbotSession.getInitialIntent());

        return map;
    }

    private ChatbotSession createNewSessionAndAssociateItWithRedcapRecordId(ChatbotDescriptor chatbotDescriptor, Map<String, String> slotData, String profile, String initialIntent, boolean sftpPersist, String redcapRecordId) throws ChatbotException  {

        Map<String, Object> redcapRecord = null;
        RedcapAccount redcapAccount = chatbotDescriptor.getRedcapAccount();
        redcapRecord = redcapService.getRedcapRecord(redcapAccount.getServerUrl(), redcapAccount.getApiToken(), redcapRecordId);
        if (redcapRecord == null || redcapRecord.isEmpty()) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_REDCAP_RECORD_ID_NOT_FOUND);
        }
        ChatbotSession newSession = this.chatbotSessionService.createAnonymousSession(chatbotDescriptor.getId(), profile, initialIntent, sftpPersist, slotData);
        chatbotSessionService.decorateChatbotSessionWithRedcapRecordId(newSession, redcapRecordId, redcapRecord);
        return  newSession;
    }


    private ChatbotSession getOrCreateRedcapChatbotSession(ChatbotDescriptor chatbotDescriptor, Map<String, String> slotData, String profile, String initialIntent, boolean sftpPersist, String redcapRecordId) throws ChatbotException {
        RedcapAccount redcapAccount = chatbotDescriptor.getRedcapAccount();
        //now we need to know what kind of cardinality we are having for the redcap tied session with the chatbot
        List<ChatbotSession> existingChatbotSessionsForRecordId = chatbotSessionService.findSessionsBasedOnRedcapRecordId(chatbotDescriptor, redcapRecordId);

        switch (redcapAccount.getSessionCardinalityType()) {
            case UNIQUE: // only one session per redcapRecordId is allowed.
                ChatbotSession mostrecentSession = existingChatbotSessionsForRecordId.stream()
                        .max(Comparator.comparing(ChatbotSession::getCreateTs))
                        .orElse(null);
                if (mostrecentSession == null) { //create a session and return it
                    return createNewSessionAndAssociateItWithRedcapRecordId(chatbotDescriptor, slotData, profile, initialIntent, sftpPersist, redcapRecordId);
                } else {
                    if (mostrecentSession.getStatus() != ChatbotSessionStatus.CLOSED)
                        return mostrecentSession;
                    return null;
                }
            case MULTIPLE: // multiple sessions per redcapRecordId is allowed, in this case the system will close older sessions (if any) and create a new one every time
                List<ChatbotSession> activeSessions = existingChatbotSessionsForRecordId.stream()
                        .filter( chatbotSession -> chatbotSession.getRedcapRecordId().equals(redcapRecordId) && chatbotSession.getStatus() != ChatbotSessionStatus.CLOSED)
                        .collect(Collectors.toList());

                for (ChatbotSession activeSession : activeSessions) {
                    chatbotSessionService.finishSession(activeSession.getId(), ChatbotSessionStatusReason.SUPERSEDED);
                }
                return createNewSessionAndAssociateItWithRedcapRecordId(chatbotDescriptor, slotData, profile, initialIntent, sftpPersist, redcapRecordId);

            case UNIQUE_ACTIVE: // the system will always return the active session (if any), if not it will create a new session and return it.
                if (existingChatbotSessionsForRecordId.isEmpty())
                    return createNewSessionAndAssociateItWithRedcapRecordId(chatbotDescriptor, slotData, profile, initialIntent, sftpPersist, redcapRecordId);
                ChatbotSession mostRecentActiveSession = existingChatbotSessionsForRecordId.stream()
                        .filter( chatbotSession -> chatbotSession.getRedcapRecordId().equals(redcapRecordId) && chatbotSession.getStatus() != ChatbotSessionStatus.CLOSED)
                        .max(Comparator.comparing(ChatbotSession::getCreateTs))
                        .orElse(null);
                if (mostRecentActiveSession!=null)
                    return mostRecentActiveSession;
                return createNewSessionAndAssociateItWithRedcapRecordId(chatbotDescriptor, slotData, profile, initialIntent, sftpPersist, redcapRecordId);
            default:
                return null;
        }
    }

    private String computeChatbotDisplayName(ChatbotSession chatbotSession) {
        String value = chatbotSession.getChatbotDisplayName();
        if (value == null || value.isBlank() || value.isEmpty()) {
            return this.defaultChatbotDisplayName;
        }
        return value;
    }

    private String computeUserDisplayName(ChatbotSession chatbotSession) {
        String value = chatbotSession.getUserDisplayName();
        if (value == null || value.isBlank() || value.isEmpty()) {
            return this.defaultUserDisplayName;
        }
        return value;
    }

    private String computeChatbotDisplayAvatar(ChatbotSession chatbotSession) {
        String value = chatbotSession.getChatbotDisplayAvatar();
        if (value == null || value.isBlank() || value.isEmpty()) {
            return this.defaultChatbotDisplayAvatar;
        }
        return value;
    }


    private String computeUserDisplayAvatar(ChatbotSession chatbotSession) {
        String value = chatbotSession.getUserDisplayAvatar();
        if (value == null || value.isBlank() || value.isEmpty()) {
            return this.defaultUserDisplayAvatar;
        }
        return value;
    }


    @Scheduled(cron = "${closeInactiveChatbotSessionsCron}")
    protected void scheduledCloseInactiveChatbotSessions() {
        List<ChatbotSession> sessionsToClose = chatbotSessionService.getNotFinishedExpiredSessions();
        for (ChatbotSession chatbotSession : sessionsToClose) {
            try {
                this.chatbotSessionService.finishSession(chatbotSession.getId(), ChatbotSessionStatusReason.EXPIRED);
                this.callbackService.addToCallbackQueue(chatbotSession.getId(), 0);
                this.sftpService.addToSftpQueue(chatbotSession.getId());
                logger.info("Closed inactive chatbot session due to expired date. Session Id: " + chatbotSession.getId() );
            } catch (ChatbotException e) {
                logger.error("Error when closing inactive chatbot session. Session Id: " + chatbotSession.getId() + ". Error: " + e.getChatbotError().getErrorMessage());
            }
        }
        logger.info("Executed scheduled method to close inactive chatbot sessions");
    }


    /***
     * Registers a new chatbot session.
     * @return                  Returns the session id created
     * @throws ChatbotException if the chatbot id informed does not exist or if the chatbot session id already exists
     */
    @Transactional
    @Override
    public Map<String, Object> registerChatbotSession(RegistrationDescriptor registrationDescriptor) throws ChatbotException {
        Long chatbotId = this.chatbotService.getChatbotIdByUrlId(registrationDescriptor.getChatbotId());
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId, false);
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST, "Chatbot url id: " + registrationDescriptor.getChatbotId());

        //check if this is a demo chatbot session, so we create only one in the server
        if (registrationDescriptor.getSessionId() !=null && registrationDescriptor.getSessionId().startsWith("demo")) {
            String chatbotSessionId = "demo-"+chatbotDescriptor.getUrlId();
            callbackService.deleteCallback(chatbotSessionId);
            sftpService.deleteSftp(chatbotSessionId);
            videoViewingEventLogService.deleteBySessionId(chatbotSessionId);
            chatbotSessionService.deleteSession(chatbotSessionId);
            registrationDescriptor.setCreateSessionSecret(chatbotDescriptor.getProperties().getCreateSessionSecret());
            registrationDescriptor.setLabel(chatbotDescriptor.getProperties().getInitialSession().getLabel());
            registrationDescriptor.setSessionId(chatbotSessionId);
        }

        if (!chatbotDescriptor.getProperties().getCreateSessionSecret().equals(registrationDescriptor.getCreateSessionSecret())) {
            pauseFor2Seconds();
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECRET_INVALID);
        }

        ChatbotSession chatbotSession = new ChatbotSession();
        chatbotSession.setChatbot(descriptorService.buildChatbot( chatbotDescriptor));
        chatbotSession.setId(registrationDescriptor.getSessionId());
        chatbotSession.setStartBy(registrationDescriptor.getStartBy());
        chatbotSession.setFinishBy(registrationDescriptor.getFinishBy());
        chatbotSession.setLabel(registrationDescriptor.getLabel());
        chatbotSession.setProfile(registrationDescriptor.getProfile());
        chatbotSession.setInitialIntent(registrationDescriptor.getInitialIntent());
        chatbotSession.setCallbackUrl(registrationDescriptor.getCallbackUrl());
        chatbotSession.setDataSlots(registrationDescriptor.getInitialData());
        chatbotSession.setChatbotDisplayName(registrationDescriptor.getChatbotDisplayName());
        chatbotSession.setChatbotDisplayAvatar(registrationDescriptor.getChatbotDisplayAvatar());
        chatbotSession.setUserDisplayName(registrationDescriptor.getUserDisplayName());
        chatbotSession.setUserDisplayAvatar(registrationDescriptor.getUserDisplayAvatar());
        chatbotSession.setPersistViaSftpWhenClosed(registrationDescriptor.isPersistViaSftpWhenClosed());
        chatbotSession.setAllowMappedTransitionInput(registrationDescriptor.getAllowMappedTransitionInput());
        chatbotSession.setOfferMappedTransitionsInputUtterance(registrationDescriptor.getOfferMappedTransitionsInputUtterance());

        chatbotSessionService.createSession(chatbotSession);
        this.createSmsSessionIfNeeded(chatbotSession, registrationDescriptor);

        Map<String, Object> map = new HashMap<>();
        map.put("sessionId", chatbotSession.getId());
        return map;
    }


    private void createSmsSessionIfNeeded(ChatbotSession chatbotSession, RegistrationDescriptor registrationDescriptor) {
        if (registrationDescriptor.getSmsPhoneNumber() == null || registrationDescriptor.getSmsPhoneNumber().isBlank())
            return;

        SmsSession smsSession = new SmsSession();
        smsSession.setId(UUID.randomUUID().toString());
        smsSession.setChatbotSession(chatbotSession);
        smsSession.setPhoneNumber(registrationDescriptor.getSmsPhoneNumber());
        smsSession.setOptOut(false);
        smsSession.setCreateTs(new Date());

        //HERE WE VALIDATE WITH TWILIO IF THE PHONE NUMBER IS A CORRECT PHONE NUMBER
        try {
            TwilioAccount twilioAccount = chatbotSession.getChatbot().getTwilioAccount();
            Twilio.init(twilioAccount.getAccountSid(), twilioAccount.getAuthToken());
            PhoneNumber phoneNumber = PhoneNumber.fetcher(smsSession.getPhoneNumber())
                    .setCountryCode("US").fetch();
            if (!phoneNumber.getValid()) {
                smsSession.setStatus(SmsSessionStatus.ERROR);
                smsSession.setStatusMsg("Invalid phone number");
            } else {
                smsSession.setStatus(SmsSessionStatus.CREATED);
            }
            smsSession.setOptOut(false);
            smsSession.setTwilioValidationObject(phoneNumber);
        } catch (Exception exception) {
            smsSession.setStatus(SmsSessionStatus.ERROR);
            smsSession.setStatusMsg(exception.getMessage());
            logger.error("Error creating SMS session.",exception);
        }
        smsSessionRepository.save(smsSession);

        this.supersedeOtherSmsSessionsIfAnay(smsSession);
    }

    private void supersedeOtherSmsSessionsIfAnay(SmsSession smsSession) {
        List<SmsSession> otherSmsSessions = smsSessionRepository.findAllByPhoneNumber(smsSession.getPhoneNumber()).stream().
                filter( sms -> !sms.getId().equals(smsSession.getId()) ).collect(Collectors.toList());

        List<SmsSession> sessionsToSupersede = new ArrayList<>();

        String twilioPhoneNumberSession = getTwilioPhoneNumberFromSmsSession(smsSession);
        otherSmsSessions.forEach(otherSmsSession -> {
            String twilioPhoneNumberOtherSession = getTwilioPhoneNumberFromSmsSession(otherSmsSession);

            if (otherSmsSession.getChatbotSession().getStatus() != ChatbotSessionStatus.CLOSED &&
                    twilioPhoneNumberOtherSession.equals(twilioPhoneNumberSession)) {
                sessionsToSupersede.add(otherSmsSession);
            }
        });

        sessionsToSupersede.stream().forEach(  sessionToSupercede -> {
            ChatbotSession chatbotSession = sessionToSupercede.getChatbotSession();
            chatbotSession.setStatus(ChatbotSessionStatus.CLOSED);
            chatbotSession.setStatusReason(ChatbotSessionStatusReason.SUPERSEDED);
            sessionToSupercede.setStatus(SmsSessionStatus.SUPERSEDED);
            smsSessionRepository.save(sessionToSupercede);
            chatbotSessionRepository.save(chatbotSession);
        });
    }

    private String getTwilioPhoneNumberFromSmsSession(SmsSession smsSession) {
        return Optional.ofNullable(smsSession)
                .map(SmsSession::getChatbotSession)
                .map(ChatbotSession::getChatbot)
                .map(Chatbot::getTwilioAccount)
                .map(TwilioAccount::getPhoneNumber)
                .orElse(null);
    }

    private void pauseFor2Seconds() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
