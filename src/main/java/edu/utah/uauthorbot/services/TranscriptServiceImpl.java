package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.enums.ConversationSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

@Service
public class TranscriptServiceImpl implements TranscriptService {

    @Autowired
    Serialization serialization;

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public Transcript generateTranscript(ActionRequest actionRequest) {
        Transcript transcript = new Transcript();
        ConversationEntry lastBotConversationEntry = null;
        for (int i = 0; i <  actionRequest.getTracker().getEvents().size(); i++) {
            HashMap eventMap = (HashMap) actionRequest.getTracker().getEvents().get(i);
            String eventName = (String)eventMap.get("event");
            if ( !(eventName.equals("bot") || eventName.equals("user"))) {
                continue;
            }
            String eventText = (String) eventMap.get("text");
            if (eventText == null || eventText.trim().isBlank() || eventText.trim().isEmpty()) {
                continue;
            }

            ConversationEntry conversationEntry = new ConversationEntry();
            if (eventName.equals("bot")) {
                MessageContent messageContent = new MessageContent(eventText);
                if (eventMap.get("data") != null) {
                    Map<Object, Object> dataMap = (Map<Object, Object>) eventMap.get("data");

                    if ( dataMap.get("buttons") != null ) {
                        ArrayList<Map<?,?>> buttons = (ArrayList<Map<?,?>>) dataMap.get("buttons");
                        buttons.forEach( button -> {
                            messageContent.getButtons().add(new MessageButton((String)button.get("title"), (String)button.get("payload")));
                        });
                    }
                }
                conversationEntry.setSource(ConversationSource.CHATBOT);
                conversationEntry.setContent(messageContent);
                lastBotConversationEntry = conversationEntry;
            } else {
                conversationEntry.setSource(ConversationSource.USER);

                if (eventText.startsWith("/") && lastBotConversationEntry != null) {
                    MessageContent messageContent = new MessageContent();
                    Optional<MessageButton> optionalMessageButton = lastBotConversationEntry.getContent().getButtons()
                            .stream()
                            .filter(button -> button.getPayload().equals(eventText))
                            .findAny();
                    if (optionalMessageButton.isPresent()) {
                        MessageButton messageButton = optionalMessageButton.get();
                        messageContent.setPayload(messageButton.getPayload());
                        messageContent.setText(messageButton.getTitle());
                        conversationEntry.setContent(messageContent);
                    } else {
                        String freeTextEntered = eventText;
                        //here we try to identify the free text slot set
                        //find the first curly bracket
                        if (eventText.startsWith("/") && eventText.indexOf("{") >= 0) {
                            try {
                                String slotSetString = eventText.substring(eventText.indexOf("{"));
                                Map<String, Object> slots = serialization.deserializeFromJson(slotSetString, (new HashMap<String, Object>()).getClass());
                                if (!slots.isEmpty()) {
                                    Map.Entry<String, Object> entry = slots.entrySet().iterator().next();
                                    freeTextEntered = (String) entry.getValue();
                                }
                            } catch (Exception ex) {
                                logger.error("Unable to retrieve free text data slot", ex);
                            }
                        }
                        conversationEntry.setContent(new MessageContent(freeTextEntered, eventText));
                    }
                } else {
                    conversationEntry.setContent(new MessageContent(eventText, eventText));
                }

                lastBotConversationEntry = null;
            }


            Double eventDateDouble = (Double) eventMap.get("timestamp");
            long eventDateMillis = eventDateDouble.longValue()*1000;

            conversationEntry.setDatetimeMillis(eventDateMillis );
            transcript.getEntries().add(conversationEntry);
        }
        return transcript;
    }


    private String getUserDisplayInput (String userIntent, ActionRequest actionRequest) {
        return null;
    }
}
