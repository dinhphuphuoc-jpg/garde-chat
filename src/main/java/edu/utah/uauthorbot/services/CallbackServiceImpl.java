package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.ChatbotSession;
import edu.utah.uauthorbot.model.descriptors.CallbackPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.CompletableFuture;

@Service
public class CallbackServiceImpl implements CallbackService {

    @Autowired
    private ChatbotSessionService chatbotSessionService;

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Async
    @Override
    public CompletableFuture<Void> execute(String chatbotSessionId) {
        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);
        RestTemplate restTemplate = new RestTemplate();
        Void voidContent = restTemplate.postForObject(chatbotSession.getCallbackUrl(), buildCallbackPayload(chatbotSession), Void.class );
        return CompletableFuture.completedFuture(voidContent);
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
        callbackPayload.setData( chatbotSession.getDataSlots() );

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
