package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.enums.ConversationSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TranscriptServiceImpl implements TranscriptService {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public Transcript generateTranscript(ActionRequest actionRequest) {
        Transcript transcript = new Transcript();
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
                conversationEntry.setSource(ConversationSource.CHATBOT);
                conversationEntry.setContent(eventText);
            } else {
                conversationEntry.setSource(ConversationSource.USER);
                /*TODO: WHEN USERS ENTER AN INTENT VIA A BUTTON, WE NEED TO GET THE LABEL OF THE BUTTON, BUT IN ORDER
                *  TO DO THAT WE NEED WHAT WAS THE SOURCE OF ORIGIN TO TRANSLATE THE BUTTON LABEL, the method
                * get userDisplayInput should translate that.*/
                conversationEntry.setContent(eventText);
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
