package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.MessageContent;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.entities.ChatbotSession;

import java.util.List;

public interface TranscriptService {
    Transcript generateTranscript(ActionRequest actionRequest);
    void appendConversationToTranscript(ChatbotSession chatbotSession, String userInput, String messageLabel, List<MessageContent> chatbotGeneratedMessages);
}
