package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.ConversationEntry;
import edu.utah.uauthorbot.model.DataSlot;
import edu.utah.uauthorbot.model.MessageButton;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


@Service
public class ChatbotSessionDataServiceImpl implements ChatbotSessionDataService {
    @Autowired
    Serialization serialization;
    @Autowired
    JdbcTemplate jdbcTemplate;
    @Autowired
    UserService userService;
    @Autowired
    ChatbotService chatbotService;
    @Autowired
    ChatbotCustodianService chatbotCustodianService;
    @Autowired
    ChatbotSessionRepository chatbotSessionRepository;
    @Autowired
    ChatbotRepository chatbotRepository;


    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public List<Map<String, Object>> getChatbotSessionData(Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor =   chatbotService.getChatbotById(chatbotId);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot( chatbotDescriptor);

        String selectString =
                "select\n" +
                "    cs.id as chatbot_session_id,\n" +
                "    cs.label,\n" +
                "    cs.is_anonymous,\n" +
                "    cs.chatbot_display_name,\n" +
                "    cs.create_ts,\n" +
                "    cs.finish_by,\n" +
                "    cs.finish_ts,\n" +
                "    cs.initial_intent,\n" +
                "    cs.last_iteraction_ts,\n" +
                "    cs.persist_sftp_when_closed,\n" +
                "    cs.profile,\n" +
                "    cs.start_by,\n" +
                "    cs.start_ts,\n" +
                "    cs.status,\n" +
                "    cs.status_reason,\n" +
                "    cs.user_display_name,\n" +
                "    cs.profile,\n" +
                "    cs.chatbot_id,\n" +
                "    cs.callback,\n" +
                "    cs.data_slots_json,\n" +
                "    cs.transcript_json,\n" +
                "    cbq.id as callback_id,\n" +
                "    cbq.status as callback_status,\n" +
                "    cbq.attempts as callback_attempts,\n" +
                "    cbq.create_ts as callback_create_ts,\n" +
                "    cbq.last_attempt_error_msg as callback_last_attempt_error_msg,\n" +
                "    cbq.last_attempt_ts callback_last_attempt_ts\n" +
                "\n" +
                "from chatbot_session cs left join callback_queue cbq on cs.id = cbq.chatbot_session_id\n" +
                "where cs.chatbot_id = ?;\n";

        List<Map<String, Object>> resultList = jdbcTemplate.queryForList(selectString, chatbotId);

        return resultList;

    }

    @Override
    public Map<String, String> getChatbotSessionCsvData(Long chatbotId, String filterId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        Chatbot chatbot = chatbotRepository.findById(chatbotId).get();
        List<ChatbotSession> chatbotSessions = chatbotSessionRepository.findAllByChatbot(chatbot);
        Map<String, String> returnMap = new HashMap<>();

        String chatbotMain = generateCsvBytesForChatbotSessionsMain(chatbotSessions);
        String chatbotSlots = generateCsvBytesForChatbotSessionsDataSlots(chatbotSessions);
        String chatbotTranscript = generateCsvBytesForChatbotSessionsTranscript(chatbotSessions);
        returnMap.put("chatbotMain", chatbotMain);
        returnMap.put("chatbotSlots", chatbotSlots);
        returnMap.put("chatbotTranscript", chatbotTranscript);

        return returnMap;
    }





    private String generateCsvBytesForChatbotSessionsMain(List<ChatbotSession> sessions) {
        StringBuilder sb =  new StringBuilder();
        // Write CSV header
        String csvHeader = "chatbot_session_id," +
                "label," +
                "is_anonymous," +
                "chatbot_display_name," +
                "create_ts," +
                "finish_by," +
                "finish_ts," +
                "initial_intent," +
                "last_iteraction_ts," +
//                "persist_sftp_when_closed," +
                "profile," +
                "start_by," +
                "start_ts," +
                "status," +
                "status_reason," +
                "user_display_name," +
                "profile," +
                "chatbot_id," +
                "callback" +
                "\n";

        sb.append(csvHeader);

        // Write CSV data
        for (ChatbotSession session : sessions) {
            String csvRow =
                cleanStringForCSV( session.getId() ) + "," +
                cleanStringForCSV( session.getLabel() )+ "," +
                session.isAnonymous() + "," +
                        cleanStringForCSV( session.getChatbotDisplayName() ) + "," +
                        session.getCreateTs() + "," +
                        session.getFinishBy() + "," +
                        session.getFinishTs() + "," +
                        cleanStringForCSV( session.getInitialIntent() ) + "," +
                        session.getLastInteractionTs() + "," +
                        cleanStringForCSV( session.getProfile() ) + "," +
                        session.getStartBy() + "," +
                        session.getStartTs() + "," +
                        session.getStatus() + "," +
                        session.getStatusReason() + "," +
                        cleanStringForCSV( session.getUserDisplayName() ) + "," +
                        cleanStringForCSV( session.getCallbackUrl() ) +
                    "\n";
            sb.append(csvRow);
        }

        return sb.toString();
    }

    private String generateCsvBytesForChatbotSessionsDataSlots(List<ChatbotSession> sessions) {
        StringBuilder sb =  new StringBuilder();

        //to identify the headers of the dataslots, we need to parse through all sessions and create a set of for the columns
        Set<String> slotSet = new LinkedHashSet<>();
        sessions.forEach( session -> {
            session.setDataSlots( serialization.deserializeFromJson(session.getDataSlotsJson(), Map.class) );
            session.getDataSlots().forEach( (k, v) -> {
                slotSet.add( k );
            } );
        } );

        // Write CSV header
        String csvHeader = "sessionId," + slotSet.stream().collect(Collectors.joining(",")) + "\n";
        sb.append(csvHeader);

        // Write CSV data
        for (ChatbotSession session : sessions) {
            StringBuilder sbCsvRow = new StringBuilder();
            sbCsvRow.append(session.getId());
            for (String slot : slotSet) {
                if (session.getDataSlots().containsKey(slot))
                    sbCsvRow.append(","+ cleanStringForCSV( session.getDataSlots().get(slot).toString() ) );
                else
                    sbCsvRow.append(",");
            };
            sbCsvRow.append("\n");
            sb.append(sbCsvRow);
        }

        return sb.toString();
    }

    private String generateCsvBytesForChatbotSessionsTranscript(List<ChatbotSession> sessions) {
        StringBuilder sb =  new StringBuilder();

        //to identify the headers of the dataslots, we need to parse through all sessions and create a set of for the columns
        Set<String> slotSet = new LinkedHashSet<>();
        sessions.forEach( session -> {
            session.setTranscript( serialization.deserializeFromJson(session.getTranscriptJson(), Transcript.class) );
        } );

        // Write CSV header
        String csvHeader = "sessionId,source,timestamp,text,payload,buttons,mediaId\n";
        sb.append(csvHeader);

        // Write CSV data
        for (ChatbotSession session : sessions) {
            if (session.getTranscript() == null)
                continue;
            for (ConversationEntry entry : session.getTranscript().getEntries()) {
                StringBuilder sbCsvRow = new StringBuilder();

                sbCsvRow.append(session.getId());
                //source
                sbCsvRow.append(",");
                sbCsvRow.append(entry.getSource().getSource());
                //timestamp
                sbCsvRow.append(",");
                Date dateTimeStamp = Date.from(Instant.ofEpochMilli( entry.getDatetimeMillis() ));
                sbCsvRow.append(dateTimeStamp);
                //text content
                sbCsvRow.append(",");
                String textContent="";
                if (entry.getContent().getCustom() != null)
                    textContent = entry.getContent().getCustom().getProfileText().getText();
                else if (entry.getContent().getText()!= null && !entry.getContent().getText().isEmpty())
                    textContent = entry.getContent().getText();
                sbCsvRow.append(cleanStringForCSV(textContent));
                //payload
                sbCsvRow.append(",");
                if (entry.getContent().getPayload()!=null && !entry.getContent().getPayload().isEmpty())
                    sbCsvRow.append( cleanStringForCSV( entry.getContent().getPayload()));
                //buttons
                sbCsvRow.append(",");
                if (!entry.getContent().getButtons().isEmpty()) {
                    String buttonsString = "";
                    for (MessageButton button : entry.getContent().getButtons()) {
                        if (!buttonsString.isEmpty())
                            buttonsString += ",";
                        buttonsString += button.getTitle() + "(" + button.getPayload() +")";
                    }
                    sbCsvRow.append(cleanStringForCSV(buttonsString));
                }

                //image
                sbCsvRow.append(",");
                if (entry.getContent().getImage()!= null && !entry.getContent().getImage().isEmpty()) {
                    sbCsvRow.append(cleanStringForCSV(entry.getContent().getImage()));
                }
                sbCsvRow.append("\n");
                sb.append(sbCsvRow);
            };
        }
        return sb.toString();
    }

    private String cleanStringForCSV(String input) {
        if (input == null || input.isBlank() || input.isEmpty())
            return "";
        // Remove commas, line breaks, and double quotes
        String cleanedString = input.replaceAll(",", "<comma>")
                .replaceAll("\\r|\\n", "<linebreak>")
                .replaceAll("\"", "<doublequote>");

        return cleanedString;
    }

}

