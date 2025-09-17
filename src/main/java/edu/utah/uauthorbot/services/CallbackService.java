package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.entities.Callback;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.CallStatus;
import edu.utah.uauthorbot.repository.CallbackRepository;
import edu.utah.uauthorbot.util.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CallbackService {

    private final ChatbotSessionService chatbotSessionService;
    private final CallbackRepository callbackRepository;
    private final TaskExecutor taskExecutor;
    private final RestTemplate restTemplate;
    private final Serialization serialization;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final DescriptorService descriptorService;

    @Value("${callbackMaxAttempts}")
    private int callbackMaxAttempts;


    public CallbackService(
            ChatbotSessionService chatbotSessionService,
            CallbackRepository callbackRepository,
            @Qualifier("taskExecutorCallbacks")
            TaskExecutor taskExecutor,
            RestTemplate restTemplate,
            Serialization serialization,
            DescriptorService descriptorService) {
        this.chatbotSessionService = chatbotSessionService;
        this.callbackRepository = callbackRepository;
        this.taskExecutor = taskExecutor;
        this.restTemplate = restTemplate;
        this.serialization = serialization;
        this.descriptorService = descriptorService;
    }


    
    public void deleteCallback(String chatbotSessionId) {
        List<Callback> callbacks = callbackRepository.findCallbackByChatbotSessionId(chatbotSessionId);
        for (Callback callback : callbacks) {
            callbackRepository.deleteById(callback.getId());
        }
    }

    
    public void addToCallbackQueue(String chatbotSessionId, Integer delayMinutes) {

        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);
        //only add to the queue sessions that have a callback URL.
        if (chatbotSession.getCallbackUrl() == null || chatbotSession.getCallbackUrl().trim().isEmpty() || chatbotSession.getCallbackUrl().trim().isBlank())
            return;

        //cancel any previous call back for this session that hasn't been exectuted, or it in error
        cancelUnsucessfullCallbacks(chatbotSession);

        Callback callback = new Callback();
        callback.setId( UUID.randomUUID().toString() );
        callback.setChatbotSession(chatbotSession);
        callback.setAttempts( 0 );
        callback.setCreateTs( Utils.now() );
        callback.setStatus( CallStatus.NEW );
        callback.setDelay_minutes(delayMinutes);

        callbackRepository.save(callback);
    }

    private void cancelUnsucessfullCallbacks(ChatbotSession chatbotSession) {
        List<Callback> callbacks = callbackRepository.findCallbackByChatbotSessionId(chatbotSession.getId());
        callbacks.forEach(callback -> {
            if (callback.getStatus() == CallStatus.NEW || callback.getStatus() == CallStatus.ERROR) {
                callback.setStatus(CallStatus.CANCELED);
                callbackRepository.save(callback);
            }
        });
    }


    @Scheduled(cron = "${callbackExecutionScheduleCron}")
    private void scheduleRunCallbacks() {
        List<Callback> newCallbacks =  callbackRepository.findAllByStatus(CallStatus.NEW);
        List<Callback> failedCallbacks =  callbackRepository.findAllByStatusAndAttemptsIsLessThanEqual(CallStatus.ERROR, callbackMaxAttempts);

        //here we filter the callbaks that must have execution delayed.
        newCallbacks = newCallbacks.stream().filter( cb -> !isCallbackInDelayTime(cb) ).collect(Collectors.toList());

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

    
    public void executeCallback(String chatbotSessionId) {
        logger.info("Executing callback id: " + chatbotSessionId);

        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);
        if (chatbotSession == null) {
            logger.error("Chatbot sessionId ("+chatbotSessionId+") not found for callback execution");
            return;
        }
        ChatbotSessionDescriptor sessionDescriptor = descriptorService.buildChatbotSessionDescriptor(chatbotSession);
        String serializedSession = serialization.serializePojo(sessionDescriptor);

        //create a HttpHeader instance
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        //create a HttpEntity instance
        HttpEntity<String> httpEntity = new HttpEntity<>(serializedSession, headers);

        ResponseEntity<String> voidResponseEntity = null;
        Exception responseException = null;

        try {
            voidResponseEntity = restTemplate.exchange(chatbotSession.getCallbackUrl(), HttpMethod.POST, httpEntity, String.class);
        } catch (Exception ex) {
            responseException = ex;
            logger.error("Error at executing callback. "+ ex.getMessage() );
        }
        List<Callback> callbacks = callbackRepository.findCallbackByChatbotSessionId(chatbotSessionId).stream().filter( cb -> cb.getStatus() != CallStatus.CANCELED ).collect(Collectors.toList());

        for (Callback callback : callbacks) {
            callback.setAttempts(callback.getAttempts() + 1);
            callback.setLastAttemptTs(Utils.now());

            if (responseException != null) {
                callback.setStatus(CallStatus.ERROR);
                callback.setLastAttemptErrorMsg(responseException.getMessage());
            } else if (voidResponseEntity != null && voidResponseEntity.getStatusCode().is2xxSuccessful()) {
                callback.setStatus(CallStatus.SUCCESS);
            } else {
                callback.setStatus(CallStatus.ERROR);
                callback.setLastAttemptErrorMsg("Error at executing callback");
            }
            callbackRepository.save(callback);
        }
    }

    /**
     * Checks if the provided callback is within the delay time.
     *
     * @param callback the callback to check
     * @return true if the callback is within the delay time, false otherwise
     */
    private boolean isCallbackInDelayTime(Callback callback) {
        if (callback.getDelay_minutes() == 0) return false;
        return callback.getCreateTs().getTime() + (callback.getDelay_minutes() * 60 * 1000) > Utils.now().getTime();
    }

}
