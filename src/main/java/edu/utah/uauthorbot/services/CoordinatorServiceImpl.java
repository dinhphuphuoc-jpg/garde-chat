package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotTrainedModelRepository;
import edu.utah.uauthorbot.util.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class CoordinatorServiceImpl implements CoordinatorService {
    @Autowired
    private ChatbotSessionService chatbotSessionService;

    @Autowired
    private CallbackService callbackService;

    @Autowired
    private SftpService sftpService;

    @Autowired
    private ChatbotService chatbotService;

    @Autowired
    private Serialization serialization;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ChatbotTrainedModelRepository chatbotTrainedModelRepository;

    @Autowired
    private ChatbotRepository chatbotRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private DescriptorService descriptorService;

    @Value("${uauthorbot.default-chatbot-display-name}")
    private String defaultChatbotDisplayName;
    @Value("${uauthorbot.default-user-display-name}")
    private String defaultUserDisplayName;
    @Value("${uauthorbot.default-chatbot-display-avatar}")
    private String defaultChatbotDisplayAvatar;
    @Value("${uauthorbot.default-user-display-avatar}")
    private String defaultUserDisplayAvatar;


    private Logger logger = LoggerFactory.getLogger(this.getClass());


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
    public Map<String, Object> getRasaServerStatus(Long chatbotId, String chatbotSessionSecret) throws ChatbotException {
        Chatbot chatbot = this.getChatbotValidatingSecret(chatbotId, chatbotSessionSecret);

        Map<String, Object> resultMap;
        try {
            Object result = restTemplate.getForObject(chatbot.getRasaServerUrl() + "/status", Object.class);
            resultMap = (Map<String, Object>) result;
        } catch (Exception ex) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_RASA_SERVER_NOT_OPERATIONAL);
        }
        return resultMap;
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
        ChatbotDescriptor chatbotDescriptor = this.chatbotService.getChatbotById(chatbotId);

        if (!chatbotDescriptor.getProperties().getCreateSessionSecret().equals(chatbotSessionSecret)) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECRET_INVALID);
        }
        return descriptorService.buildChatbot(chatbotDescriptor);
    }



    /***
         * Retrieves the Chatbot server URL (Rasa Server) that runs that has that chatbot service loaded
         * The following steps:
         * 1. Retrieves the chatbot id for the current chatbot session id
         * 2. Find the URL of the rasa server running that chatbot instance, if any.
         *  2.1. If no chatbot server running the instance, a new rasa server will be spawn
         *       and have the chatbot model loaded to it
         * 3. Return the URL for that server.
         *
         * @param chatbotSessionId
         * @param profile: the profile parameter is only necessary when launching an anonymous session, otherwhise not necessary
         * @return
         * @throws ChatbotException if the chatbot session ID is not present or if is has already finished
         *                          or if for any other motive the chatbot can't be initiated (e.g. outside of time window)
         */
    @Override
    public Map<String, Object> launchChatbotSession(String chatbotSessionId, String profile, String initialIntent, boolean sftpPersist, Map<String, String> slotData) throws ChatbotException {
        ChatbotSession chatbotSession;

        //check if this chatbot session will be anonymous or not
        if (chatbotSessionId.startsWith("chatbot-")) {
            //here we register a anonymous session on the fly
            Long chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotSessionId.substring(8));
            chatbotSession = this.chatbotSessionService.createAnonymousSession(chatbotId, profile, initialIntent, sftpPersist, slotData);
        } else {
            chatbotSession = chatbotSessionService.getById(chatbotSessionId);
        }



        Map<String, Object> map = new HashMap<>();

        if (chatbotSession == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);

        if (chatbotSession.getStatus() == ChatbotSessionStatus.CLOSED)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_CLOSED);

        map.put("sessionId", chatbotSession.getId());
        map.put("chatbotDisplayName", computeChatbotDisplayName(chatbotSession));
        map.put("userDisplayName", computeUserDisplayName(chatbotSession));
        map.put("chatbotDisplayAvatar", computeChatbotDisplayAvatar(chatbotSession));
        map.put("userDisplayAvatar", computeUserDisplayAvatar(chatbotSession));
        map.put("profile", chatbotSession.getProfile());

        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotSession.getChatbot() );

        map.put("botTypingCharactersPerSecond", chatbotDescriptor.getProperties().getBotTypingCharactersPerSecond());
        map.put("label", chatbotSession.getLabel());
        map.put("language", slotData.containsKey("language") ? slotData.get("language") : "");

        if (chatbotSession.getStatus() == ChatbotSessionStatus.IN_PROGRESS) {//here we will resume the chat
            map.put("transcript", chatbotSession.getTranscript());
            return map;
        }
        map.put("initialIntent", chatbotSession.getInitialIntent());

        /*THIS IF STATEMENT WILL LIKELY BE REMOVED WHEN WE COMPLETELY GET RID OF RASA SERVER*/
        if (chatbotSession.getChatbot().getRasaServerUrl() != null && !chatbotSession.getChatbot().getRasaServerUrl().trim().isEmpty())
            checkAndWaitTillChatbotTrainedModelIsLoadedByRasa(chatbotSession.getChatbot().getId());

        return map;
    }

    private void checkAndWaitTillChatbotTrainedModelIsLoadedByRasa(long chatbotId) {
        final int maxNumberOfAttempts = 10;
        int currentAttempt = 0;
        try {
            do {
                Date rasaLoadDate = jdbcTemplate.queryForObject("select loaded_by_rasa_ts from chatbot_trained_model where chatbot_id = ? and is_current = ?", Date.class, chatbotId, true);
                if (rasaLoadDate != null)
                    return;
                TimeUnit.SECONDS.sleep(3);
            } while (++currentAttempt < maxNumberOfAttempts);
        } catch (InterruptedException ex) {
            logger.error("Problem waiting for trained model to be loaded", ex);
        }

        logger.error("Max wait time to load trained model exceeded.");
    }

    /*TODO: EMERSON'S NOTE: Not sure if this should stay in the coordinator or a separate service for it*/
    @Override
    public String getCurrentHashTrainedModel(long chatbotId) {
        //here we are using JDBC template for performance.

        //set all previous chatbot trained models current flag to false (if any)
        try {
            String currentHash = jdbcTemplate.queryForObject("select trained_content_hash from chatbot_trained_model where chatbot_id = ? and is_current = ?", String.class, chatbotId, true);
            return currentHash;
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    @Override
    public byte[] getTrainedModel(Long chatbotId, String trainedContentHash) {
        //here we are using JDBC template for performance.

        //set all previous chatbot trained models current flag to false (if any)
        byte[] trainedModel = jdbcTemplate.queryForObject("select lo_get(trained_content_model) from chatbot_trained_model where chatbot_id = ? and trained_content_hash = ? ", byte[].class, chatbotId, trainedContentHash);
        return trainedModel;
    }


    @Override
    public void markChatbotTrainedModelAsLoadedByRasa(Long chatbotId, String trainedContentHash) {
        String sql = "update chatbot_trained_model set loaded_by_rasa_ts = ? where chatbot_id = ? and trained_content_hash = ?";
        jdbcTemplate.update(sql, Utils.now(), chatbotId, trainedContentHash);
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
                this.callbackService.addToCallbackQueue(chatbotSession.getId());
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
    @Override
    public Map<String, Object> registerChatbotSession(RegistrationDescriptor registrationDescriptor) throws ChatbotException {
        Long chatbotId = this.chatbotService.getChatbotIdByUrlId(registrationDescriptor.getChatbotId());
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId);
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST, "Chatbot url id: " + registrationDescriptor.getChatbotId());

        //check if this is a demo chatbot session, so we create only one in the server
        if (registrationDescriptor.getSessionId().startsWith("demo")) {
            String chatbotSessionId = "demo-"+chatbotDescriptor.getUrlId();
            this.callbackService.deleteCallback(chatbotSessionId);
            this.sftpService.deleteSftp(chatbotSessionId);
            this.chatbotSessionService.deleteSession(chatbotSessionId);
            registrationDescriptor.setCreateSessionSecret(chatbotDescriptor.getProperties().getCreateSessionSecret());
            registrationDescriptor.setLabel(chatbotDescriptor.getProperties().getInitialSession().getLabel());
            registrationDescriptor.setSessionId(chatbotSessionId);
        }

        if (!chatbotDescriptor.getProperties().getCreateSessionSecret().equals(registrationDescriptor.getCreateSessionSecret())) {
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

        this.chatbotSessionService.createSession(chatbotSession);

        Map<String, Object> map = new HashMap<>();
        map.put("sessionId", chatbotSession.getId());
        return map;
    }

}
