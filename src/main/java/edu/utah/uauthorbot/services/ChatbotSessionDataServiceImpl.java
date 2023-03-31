package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.DataSlot;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import edu.utah.uauthorbot.util.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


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


    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public List<Map<String, Object>> getChatbotSessionData(Long chatbotId) throws ChatbotException {
        String username = userService.getUsernameFromLoggedUser();

        Chatbot chatbot = chatbotService.getChatbotById(chatbotId);

        if (!chatbotCustodianService.isUserCustodianOfChatbot(username, chatbot)) {
            logger.error("Non custodian user attempt to retrieve chatbot session data. Chatbot ID:" + chatbotId + ", Username: " +username);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_CHATBOT_CUSTODIAN);
        }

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
        logger.info("User retrieved chatbot session data. Chatbot ID:" + chatbotId + ", Username: " +username);

        return resultList;

    }
}

