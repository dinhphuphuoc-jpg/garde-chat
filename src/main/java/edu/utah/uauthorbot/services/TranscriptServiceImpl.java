package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ConversationSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;


/**
 *
 */
@Service
public class TranscriptServiceImpl implements TranscriptService {

    @Autowired
    Serialization serialization;

    @Autowired
    ChatbotSessionService chatbotSessionService;

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void appendConversationToTranscript(ChatbotSession chatbotSession, String userInput, String messageLabel, List<MessageContent> chatbotGeneratedMessages) {
        chatbotSession.setTranscript(serialization.deserializeFromJson(chatbotSession.getTranscriptJson(), Transcript.class ));
        long currentTimeMilis = Instant.now().toEpochMilli();
        Transcript transcript = chatbotSession.getTranscript();
        if (transcript == null) {
            transcript = new Transcript();
        }

        /*Put a conversation entry from the user*/
        ConversationEntry userConversationEntry = new ConversationEntry();
        userConversationEntry.setDatetimeMillis(currentTimeMilis);
        userConversationEntry.setSource(ConversationSource.USER);
        MessageContent userMessageContent = new MessageContent();
        userMessageContent.setText(messageLabel);
        userMessageContent.setPayload(userInput);
        userConversationEntry.setContent(userMessageContent);
        transcript.getEntries().add(userConversationEntry);

        /*Enter conversation entries from the bot*/
        for (MessageContent botMessageContent : chatbotGeneratedMessages) {
            ConversationEntry botConversationEntry = new ConversationEntry();
            botConversationEntry.setContent(botMessageContent);
            botConversationEntry.setDatetimeMillis(currentTimeMilis);
            botConversationEntry.setSource(ConversationSource.CHATBOT);
            transcript.getEntries().add(botConversationEntry);
        }

        String serializedTranscript = serialization.serializePojo(transcript);

        try {
            this.chatbotSessionService.updateSession(chatbotSession.getId(), serializedTranscript, chatbotSession.getDataSlotsJson());
        } catch (ChatbotException ex) {
            logger.error("Error at saving session data for updating chatbot transcript", ex);
        }

    }


}
