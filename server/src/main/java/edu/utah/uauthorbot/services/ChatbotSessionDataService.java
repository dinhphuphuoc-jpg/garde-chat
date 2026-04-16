package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.ConversationEntry;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.entities.SmsSession;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import edu.utah.uauthorbot.repository.SmsSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class ChatbotSessionDataService {
    private final JdbcTemplate jdbcTemplate;
    private final ChatbotService chatbotService;
    private final ChatbotCustodianService chatbotCustodianService;
    private final ChatbotSessionRepository chatbotSessionRepository;
    private final ChatbotRepository chatbotRepository;
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final SmsSessionRepository smsSessionRepository;

    public ChatbotSessionDataService(
            JdbcTemplate jdbcTemplate,
            ChatbotService chatbotService,
            ChatbotCustodianService chatbotCustodianService,
            ChatbotSessionRepository chatbotSessionRepository,
            ChatbotRepository chatbotRepository, SmsSessionRepository smsSessionRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.chatbotService = chatbotService;
        this.chatbotCustodianService = chatbotCustodianService;
        this.chatbotSessionRepository = chatbotSessionRepository;
        this.chatbotRepository = chatbotRepository;
        this.smsSessionRepository = smsSessionRepository;
    }


    /**
     * Retrieves session data for a given chatbot based on the specified chatbot ID and chatbot session ID.
     * The method verifies if the logged-in user is a custodian of the specified chatbot
     * and retrieves relevant session information from the database.
     *
     * @param chatbotId the unique identifier for the chatbot whose session data is to be retrieved
     * @param chatbotSessionId the unique identifier for a specific chatbot session; if null, retrieves all sessions for the chatbot
     * @return a list of maps where each map contains key-value pairs representing session data, such as session details and delivery type (SMS or WEB)
     * @throws ChatbotException if there is an error in verifying the user's permissions or retrieving the session data
     */
    public List<Map<String, Object>> getChatbotSessionData(String chatbotId, String chatbotSessionId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor =   chatbotService.getChatbotById(chatbotId, false);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot( chatbotDescriptor);
        logger.info("Retrieving session data for chatbot id: " + chatbotId);

        String chatbotSessionIdWhereClause = chatbotSessionId != null ? " and cs.id = ? " : "";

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
                "    cs.launch_ip_address,\n" +
                "    cs.profile,\n" +
                "    cs.chatbot_id,\n" +
                "    cs.callback,\n" +
                "    cs.data_slots_json,\n" +
                "    cs.transcript_json,\n" +
                "    ss.id as sms_session_id\n " +
//                "    cbq.id as callback_id,\n" +
//                "    cbq.status as callback_status,\n" +
//                "    cbq.attempts as callback_attempts,\n" +
//                "    cbq.create_ts as callback_create_ts,\n" +
//                "    cbq.last_attempt_error_msg as callback_last_attempt_error_msg,\n" +
//                "    cbq.last_attempt_ts callback_last_attempt_ts\n" +
                "\n" +
                "from chatbot_session cs left outer join sms_session ss on (cs.id = ss.chatbot_session_id)\n" +
                "where cs.chatbot_id = ? "+ chatbotSessionIdWhereClause +";\n";

        List<Map<String, Object>> resultList = chatbotSessionId != null ? jdbcTemplate.queryForList(selectString, chatbotId, chatbotSessionId) : jdbcTemplate.queryForList(selectString, chatbotId);
        resultList.forEach( map -> {
            if (map.get("sms_session_id") != null ) {
                map.put("delivery_type", "SMS");
            } else {
                map.put("delivery_type", "WEB");
            }
        });

        return resultList;
    }

    
    public Map<String, String> getChatbotSessionCsvData(String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId, true);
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
                "last_interaction_ts," +
//                "persist_sftp_when_closed," +
                "profile," +
                "start_by," +
                "start_ts," +
                "status," +
                "status_reason," +
                "user_display_name," +
                "callback," +
                "delivery_type" +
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
                cleanStringForCSV( session.getCallbackUrl() ) + "," +
                deliveryType(session) +
                "\n";
            sb.append(csvRow);
        }

        return sb.toString();
    }

    private String deliveryType (ChatbotSession chatbotSession) {
        boolean isSmsSession = smsSessionRepository.findByChatbotSession(chatbotSession).isPresent();
        if (isSmsSession) {
            return "SMS";
        } else {
            return "WEB";
        }
    }

    private String generateCsvBytesForChatbotSessionsDataSlots(List<ChatbotSession> sessions) {
        StringBuilder sb =  new StringBuilder();

        //to identify the headers of the dataslots, we need to parse through all sessions and create a set of for the columns
        Set<String> slotSet = new LinkedHashSet<>();
        sessions.forEach( session -> {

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
                if (session.getDataSlots().containsKey(slot) && session.getDataSlots().get(slot) != null)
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

        // Write CSV header
        String csvHeader = "sessionId,source,timestamp,text,payload,mediaId,isLlmNode,modelName,llmResponseTimeMs,inputTokenCount,outputTokenCount\n";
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
                if (entry.getContent().getText()!= null && !entry.getContent().getText().isEmpty())
                    textContent = entry.getContent().getText();
                sbCsvRow.append(cleanStringForCSV(textContent));
                //payload
                sbCsvRow.append(",");
                if (entry.getContent().getPayload()!=null && !entry.getContent().getPayload().isEmpty())
                    sbCsvRow.append( cleanStringForCSV( entry.getContent().getPayload()));

                //image
                sbCsvRow.append(",");
                if (entry.getContent().getImage()!= null && !entry.getContent().getImage().isEmpty()) {
                    sbCsvRow.append(cleanStringForCSV(entry.getContent().getImage()));
                }

                //llm node
                sbCsvRow.append(",");
                if (entry.getContent().getLlmMetadata()!= null && !entry.getContent().getLlmMetadata().isEmpty())
                    sbCsvRow.append(true);
                else
                    sbCsvRow.append(false);

                //llmModel
                sbCsvRow.append(",");
                if (entry.getContent().getLlmMetadata()!= null && !entry.getContent().getLlmMetadata().isEmpty() && entry.getContent().getLlmMetadata().get("modelName") != null)
                    sbCsvRow.append(cleanStringForCSV(entry.getContent().getLlmMetadata().get("modelName").toString()));

                //responseTimeMs
                sbCsvRow.append(",");
                if (entry.getContent().getLlmMetadata()!= null && !entry.getContent().getLlmMetadata().isEmpty() && entry.getContent().getLlmMetadata().get("responseTimeMs") != null)
                    sbCsvRow.append(cleanStringForCSV(entry.getContent().getLlmMetadata().get("responseTimeMs").toString()));

                //inputTokenCount
                sbCsvRow.append(",");
                if (entry.getContent().getLlmMetadata()!= null && !entry.getContent().getLlmMetadata().isEmpty() && entry.getContent().getLlmMetadata().get("inputTokenCount") != null)
                    sbCsvRow.append(cleanStringForCSV(entry.getContent().getLlmMetadata().get("inputTokenCount").toString()));

                //outputTokenCount
                sbCsvRow.append(",");
                if (entry.getContent().getLlmMetadata()!= null && !entry.getContent().getLlmMetadata().isEmpty() && entry.getContent().getLlmMetadata().get("outputTokenCount") != null)
                    sbCsvRow.append(cleanStringForCSV(entry.getContent().getLlmMetadata().get("outputTokenCount").toString()));

                sbCsvRow.append("\n");
                sb.append(sbCsvRow);
            };
        }
        return sb.toString();
    }

//    private String cleanStringForCSV(String input) {
//        if (input == null || input.isBlank() || input.isEmpty())
//            return "";
//        // Remove commas, line breaks, and double quotes
//        String cleanedString = input.replaceAll(",", "<comma>")
//                .replaceAll("\\r|\\n", "<linebreak>")
//                .replaceAll("\"", "<doublequote>");
//
//        return cleanedString;
//    }

    private static String cleanStringForCSV(String value) {
        if (value == null) {
            return "";
        }

        // Escape internal quotes by doubling them
        String cleaned = value.replace("\"", "\"\"");

        // Fields must be quoted if they contain:
        // comma, quote, newline, carriage return, or leading/trailing spaces
        boolean mustQuote =
                cleaned.contains(",") ||
                cleaned.contains("\"") ||
                cleaned.contains("\n") ||
                cleaned.contains("\r") ||
                cleaned.startsWith(" ") ||
                cleaned.endsWith(" ");

        if (mustQuote) {
            cleaned = "\"" + cleaned + "\"";
        }

        return cleaned;
    }


}

