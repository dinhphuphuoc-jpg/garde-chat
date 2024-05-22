package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.ConversationEntry;
import edu.utah.uauthorbot.model.MessageContent;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ConversationSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;


/**
 *
 */
@Service
public class TranscriptServiceImpl implements TranscriptService {
    private final ChatbotSessionService chatbotSessionService;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public TranscriptServiceImpl(ChatbotSessionService chatbotSessionService) {
        this.chatbotSessionService = chatbotSessionService;
    }

    @Override
    public void appendConversationToTranscript(ChatbotSession chatbotSession, String userInput, String messageLabel, List<MessageContent> chatbotGeneratedMessages, ChatNode chatNode) {
        long currentTimeMilis = Instant.now().toEpochMilli();
        Transcript transcript = chatbotSession.getTranscript();
        if (transcript == null) {
            transcript = new Transcript();
        }
        String chatNodeId = chatNode != null ? chatNode.getId() : null;

        /*Put a conversation entry from the user*/
        ConversationEntry userConversationEntry = new ConversationEntry();
        userConversationEntry.setDatetimeMillis(currentTimeMilis);
        userConversationEntry.setSource(ConversationSource.USER);
        userConversationEntry.setChatNodeId(chatNodeId);
        MessageContent userMessageContent = new MessageContent();
        userMessageContent.setText(messageLabel);
        userMessageContent.setPayload(userInput);
        userConversationEntry.setContent(userMessageContent);
        transcript.getEntries().add(userConversationEntry);

        /*Enter conversation entries from the bot*/
        for (MessageContent botMessageContent : chatbotGeneratedMessages) {
            ConversationEntry botConversationEntry = new ConversationEntry();
            botConversationEntry.setChatNodeId(chatNode.getId());
            botConversationEntry.setContent(botMessageContent);
            botConversationEntry.setDatetimeMillis(currentTimeMilis);
            botConversationEntry.setSource(ConversationSource.CHATBOT);
            transcript.getEntries().add(botConversationEntry);
        }

        try {
            this.chatbotSessionService.updateSessionTranscript(chatbotSession.getId(), transcript);
        } catch (ChatbotException ex) {
            logger.error("Error at saving session data for updating chatbot transcript", ex);
        }

    }


}
