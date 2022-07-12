package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.Chatbot;
import edu.utah.uauthorbot.model.ChatbotSession;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CoordinatorServiceImpl implements CoordinatorService {
    @Autowired
    private ChatbotSessionService chatbotSessionService;

    @Autowired
    private CallbackService callbackService;

    @Autowired
    private ChatbotService chatbotService;

    @Value("${rasa.serverurl}")
    private String rasaServerUrl;



    private Logger logger = LoggerFactory.getLogger(this.getClass());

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
     * @return
     * @throws ChatbotException if the chatbot session ID is not present or if is has already finished
     *                          or if for any other motive the chatbot can't be initiated (e.g. outside of time window)
     */
    @Override
    public Map<String, Object> launchChatbotSession(String chatbotSessionId) throws ChatbotException {
        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);

        if (chatbotSession == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_DOES_NOT_EXIST);

        if (chatbotSession.getStatus() == ChatbotSessionStatus.CLOSED)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_CLOSED);


        /*TODO: HERE GOES THE CODE TO FIND WHERE THE CHATBOT RASA SERVER IS AND SPAWN A NEW SERVER IF NEEDED,
        *  FOR NOW, WE JUST RETURN THE LOCAL SERVER */

        Map<String, Object> map = new HashMap<>();
        map.put("rasaServerUrl", this.rasaServerUrl);
        map.put("initialIntent", chatbotSession.getInitialIntent());
        return map;
    }


    @Scheduled(cron = "${closeInactiveChatbotSessionsCron}")
    private void scheduledCloseInactiveChatbotSessions() {
        List<ChatbotSession> sessionsToClose = chatbotSessionService.getNotFinishedExpiredSessions();
        for (ChatbotSession chatbotSession : sessionsToClose) {
            try {
                this.chatbotSessionService.finishSession(chatbotSession.getId(), ChatbotSessionStatusReason.EXPIRED);
                this.callbackService.addToCallbackQueue(chatbotSession.getId());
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
        Chatbot chatbot = chatbotService.getChatbotById(registrationDescriptor.getChatbotId());
        if (chatbot == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST, "Chatbot id: " + registrationDescriptor.getChatbotId());

        //check if this is a demo chatbot session, so we create only one in the server
        if (registrationDescriptor.getSessionId().startsWith("demo")) {
            String chatbotSessionId = "demo-"+chatbot.getId();
            this.callbackService.deleteCallback(chatbotSessionId);
            this.chatbotSessionService.deleteSession(chatbotSessionId);
            registrationDescriptor.setSessionId(chatbotSessionId);
        }


        ChatbotSession chatbotSession = new ChatbotSession();
        chatbotSession.setChatbot(chatbot);
        chatbotSession.setId(registrationDescriptor.getSessionId());
        chatbotSession.setStartBy(registrationDescriptor.getStartBy());
        chatbotSession.setFinishBy(registrationDescriptor.getFinishBy());
        chatbotSession.setInitialIntent(registrationDescriptor.getInitialIntent());
        chatbotSession.setCallbackUrl(registrationDescriptor.getCallbackUrl());
        chatbotSession.setDataSlots(registrationDescriptor.getInitialData());

        this.chatbotSessionService.createSession(chatbotSession);

        Map<String, Object> map = new HashMap<>();
        map.put("sessionId", chatbotSession.getId());
        return map;
    }

}
