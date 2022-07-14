package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.Callback;
import edu.utah.uauthorbot.model.ChatbotSession;
import edu.utah.uauthorbot.model.descriptors.CallbackPayload;
import edu.utah.uauthorbot.model.enums.CallbackStatus;
import edu.utah.uauthorbot.repository.CallbackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class CallbackServiceImpl implements CallbackService {

    @Autowired
    private ChatbotSessionService chatbotSessionService;

    @Autowired
    private CallbackRepository callbackRepository;

    @Autowired
    private Serialization serialization;

    @Autowired
    private TaskExecutor taskExecutor;

    @Autowired
    private RestTemplate restTemplate;


    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${callbackMaxAttempts}")
    private int callbackMaxAttempts;


    @Override
    public void deleteCallback(String chatbotSessionId) {
        Callback callback = callbackRepository.findCallbackByChatbotSessionId(chatbotSessionId);
        if (callback == null)
            return;
        callbackRepository.deleteById(callback.getId());
    }

    @Override
    public void addToCallbackQueue(String chatbotSessionId) {
        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);

        //only add to the queue sessions that have a callback URL.
        if (chatbotSession.getCallbackUrl() == null || chatbotSession.getCallbackUrl().trim().isEmpty() || chatbotSession.getCallbackUrl().trim().isBlank())
            return;

        Callback callback = new Callback();
        callback.setId( UUID.randomUUID().toString() );
        callback.setChatbotSession(chatbotSession);
        callback.setAttempts( 0 );
        callback.setCreateTs( Utils.now() );
        callback.setStatus( CallbackStatus.NEW );
        callbackRepository.save(callback);
    }


    @Scheduled(cron = "${callbackExecutionScheduleCron}")
    private void scheduleRunCallbacks() {
        List<Callback> newCallbacks =  callbackRepository.findAllByStatus(CallbackStatus.NEW);
        List<Callback> failedCallbacks =  callbackRepository.findAllByStatusAndAttemptsIsLessThanEqual(CallbackStatus.ERROR, callbackMaxAttempts);

        List<Callback> allCallbacks = new ArrayList<>();
        allCallbacks.addAll(newCallbacks);
        allCallbacks.addAll(failedCallbacks);

        for (int i = 0; i< allCallbacks.size(); i++) {
            Callback callback = allCallbacks.get(i);
            taskExecutor.execute(taskCallback(callback.getChatbotSession().getId()));
        };
        logger.info("Callback Scheduled method Executed");
    }

    private Runnable taskCallback(String chatbotSessionId) {
        return () -> {
            this.executeCallback(chatbotSessionId);
        };
    }

    @Override
    public void executeCallback(String chatbotSessionId) {
        logger.info("Executing callback id: " + chatbotSessionId);

        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);
        if (chatbotSession == null) {
            logger.error("Chatbot sessionId ("+chatbotSessionId+") not found for callback execution");
            return;
        }
        HttpEntity<CallbackPayload> httpEntity = new HttpEntity<>(buildCallbackPayload(chatbotSession));

        ResponseEntity<Object> voidResponseEntity = null;
        Exception responseException = null;

        try {
            voidResponseEntity = restTemplate.exchange(chatbotSession.getCallbackUrl(), HttpMethod.POST, httpEntity, Object.class);
        } catch (Exception ex) {
            responseException = ex;
            logger.error("Error at executing callback. "+ ex.getMessage() );
        }
        Callback callback = callbackRepository.findCallbackByChatbotSessionId(chatbotSessionId);
        callback.setAttempts( callback.getAttempts() + 1 );
        callback.setLastAttemptTs( Utils.now() );

        if (responseException != null) {
            callback.setStatus(CallbackStatus.ERROR);
            callback.setLastAttemptErrorMsg(responseException.getMessage());
        } else if (voidResponseEntity != null && voidResponseEntity.getStatusCodeValue() == 200) {
            callback.setStatus(CallbackStatus.SUCCESS);
        } else {
            callback.setStatus(CallbackStatus.ERROR);
            callback.setLastAttemptErrorMsg("Error at executing callback");
        }
        callbackRepository.save(callback);
    }

    private CallbackPayload buildCallbackPayload(ChatbotSession chatbotSession) {
        CallbackPayload callbackPayload = new CallbackPayload();
        callbackPayload.setSessionId( chatbotSession.getId() );
        callbackPayload.setTranscript( chatbotSession.getTranscript() );
        String status;
        switch (chatbotSession.getStatus()) {
            case IN_PROGRESS:
                status = "IN_PROGRESS";
                break;
            case CLOSED:
                status = "CLOSED";
                break;
            case CREATED:
                status = "CREATED";
                break;
            default:
                status = "";
                break;
        }

        callbackPayload.setStatus( status );
        callbackPayload.setCreateTsMillis( chatbotSession.getCreateTs().toInstant().toEpochMilli() );
        callbackPayload.setFinishTsMillis( chatbotSession.getFinishTs().toInstant().toEpochMilli() );
        callbackPayload.setData( serialization.deserializeDataSlots( chatbotSession.getDataSlotsJson()) );

        String statusReason;
        switch (chatbotSession.getStatusReason()) {
            case FINISHED_BY_USER:
                statusReason = "FINISHED_BY_USER";
                break;
            case EXPIRED:
                statusReason = "EXPIRED";
                break;
            default:
                statusReason = "";
                break;
        }

        callbackPayload.setStatusReason(statusReason);
        return callbackPayload;
    }
}
