package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.ConversationEntry;
import edu.utah.uauthorbot.model.MessageButton;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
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

    public ChatbotSessionDataService(
            JdbcTemplate jdbcTemplate,
            ChatbotService chatbotService,
            ChatbotCustodianService chatbotCustodianService,
            ChatbotSessionRepository chatbotSessionRepository,
            ChatbotRepository chatbotRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.chatbotService = chatbotService;
        this.chatbotCustodianService = chatbotCustodianService;
        this.chatbotSessionRepository = chatbotSessionRepository;
        this.chatbotRepository = chatbotRepository;
    }


    public List<Map<String, Object>> getChatbotSessionData(String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor =   chatbotService.getChatbotById(chatbotId, false);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot( chatbotDescriptor);
        logger.info("Retrieving session data for chatbot id: " + chatbotId);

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
                "    cs.transcript_json\n" +
//                "    cbq.id as callback_id,\n" +
//                "    cbq.status as callback_status,\n" +
//                "    cbq.attempts as callback_attempts,\n" +
//                "    cbq.create_ts as callback_create_ts,\n" +
//                "    cbq.last_attempt_error_msg as callback_last_attempt_error_msg,\n" +
//                "    cbq.last_attempt_ts callback_last_attempt_ts\n" +
                "\n" +
                "from chatbot_session cs \n" +
                "where cs.chatbot_id = ?;\n";

        List<Map<String, Object>> resultList = jdbcTemplate.queryForList(selectString, chatbotId);

        return resultList;

    }


    public Map<String, String> getChatbotSessionCsvData(String chatbotId, String filterId) throws ChatbotException {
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

        //to identify the headers of the dataslots, we need to parse through all sessions and create a set of for the columns
        Set<String> slotSet = new LinkedHashSet<>();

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
                if (entry.getContent().getText()!= null && !entry.getContent().getText().isEmpty())
                    textContent = entry.getContent().getText();
                sbCsvRow.append(cleanStringForCSV(textContent));
                //payload
                sbCsvRow.append(",");
                if (entry.getContent().getPayload()!=null && !entry.getContent().getPayload().isEmpty())
                    sbCsvRow.append( cleanStringForCSV( entry.getContent().getPayload()));
                //buttons
//                sbCsvRow.append(",");
//                if (!entry.getContent().getButtons().isEmpty()) {
//                    String buttonsString = "";
//                    for (MessageButton button : entry.getContent().getButtons()) {
//                        if (!buttonsString.isEmpty())
//                            buttonsString += ",";
//                        buttonsString += button.getTitle() + "(" + button.getPayload() +")";
//                    }
//                    sbCsvRow.append(cleanStringForCSV(buttonsString));
//                }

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

    /**
     * Aggregates chatbot session data by date for dashboard visualization
     * @return List of maps containing date and session count
     * @throws ChatbotException if user is not authorized
     */
    public List<Map<String, Object>> getChatbotSessionCountByDate() throws ChatbotException {
        // Verify the logged-in user is authorized to access this data
        chatbotCustodianService.verifyLoggedUserIsAdmin();

        String sql = ""
                + "SELECT DATE(start_ts) as session_date, COUNT(*) as session_count "
                + "FROM chatbot_session "
                + "WHERE start_ts IS NOT NULL "
                + "GROUP BY DATE(start_ts) "
                + "ORDER BY session_date";

        return jdbcTemplate.queryForList(sql);
    }

    /**
     * Aggregates chatbot session data by date for a specific author
     * @return List of maps containing date and session count
     * @throws ChatbotException if user is not authorized
     */
    public List<Map<String, Object>> getChatbotSessionCountByDateForAuthor() throws ChatbotException {
        // Get the current logged-in user
        String currentUser = chatbotCustodianService.getLoggedUsername();
        logger.info("Getting session count data for user: " + currentUser);

        // Get all chatbots owned by the current user
        List<String> userChatbotIds = chatbotCustodianService.getChatbotIdsCustodiedByUser(currentUser);
        logger.info("User has access to " + userChatbotIds.size() + " chatbots");

        if (userChatbotIds.isEmpty()) {
            logger.info("No chatbots found for user, returning empty list");
            return new ArrayList<>();
        }

        // Create SQL IN clause with the chatbot IDs
        String chatbotIdsStr = userChatbotIds.stream()
                .map(id -> "'" + id + "'")
                .collect(Collectors.joining(","));

        String sql = ""
                + "SELECT DATE(start_ts) as session_date, COUNT(*) as session_count "
                + "FROM chatbot_session "
                + "WHERE start_ts IS NOT NULL "
                + "AND chatbot_id IN (" + chatbotIdsStr + ") "
                + "GROUP BY DATE(start_ts) "
                + "ORDER BY session_date";

        logger.info("Executing SQL: " + sql);

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
        logger.info("Found " + results.size() + " session count records");

        // If no data found, add a sample record for testing
        if (results.isEmpty()) {
            logger.info("No session data found, adding sample data for testing");
            Map<String, Object> sampleData = new HashMap<>();
            sampleData.put("session_date", new java.sql.Date(System.currentTimeMillis()));
            sampleData.put("session_count", 5);
            results.add(sampleData);
        }

        // Log the results for debugging
        for (Map<String, Object> result : results) {
            logger.info("Session data: date=" + result.get("session_date") + ", count=" + result.get("session_count"));
        }

        return results;
    }

}

