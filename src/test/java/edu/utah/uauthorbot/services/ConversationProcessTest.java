package edu.utah.uauthorbot.services;

import com.google.gson.internal.LinkedTreeMap;
import edu.utah.uauthorbot.model.MessageContent;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(args = {"username=admin",
        "password=secret123",
        "title=testbottitle",
        "urlId=testbot",
        "openaiapikey=openaiapikey",
        "importfile=./src/test/resources/TestBot.json"})
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ConversationProcessTest {
    @Autowired
    private CoordinatorService coordinatorService;

    @Autowired
    private ChatbotService chatbotService;

    @Autowired
    private ChatbotSessionService chatbotSessionService;

    @Autowired
    private Serialization serialization;

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void conversationIntegrationTest() throws Exception {
        //1. verify the bot is loaded
        Long chatbotId = chatbotService.getChatbotIdByUrlId("testbot");
        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId, false);
        assertNotNull(chatbotDescriptor);
        assertEquals("testbottitle", chatbotDescriptor.getTitle());
        assertTrue(chatbotDescriptor.getChatNodes().size() >0);
        assertTrue(chatbotDescriptor.getNodeTransitions().size() >0);


        //2. register a chatbot session
        Map<String, Object> sessionMap = coordinatorService.registerChatbotSession(createRegistrationDescriptor(chatbotDescriptor));
        assertNotNull(sessionMap);
        assertTrue(sessionMap.containsKey("sessionId"));
        String sessionId = (String) sessionMap.get("sessionId");
        checkStatusSessionIs(ChatbotSessionStatus.CREATED, sessionId);

        //3. Launch a chatbot session
        Map<String, Object> launchResult = coordinatorService.launchChatbotSession(sessionId, "profile", "initial-node-6ecdb372-853d-7357-b7c1-3c4c5e8c195e", true, new HashMap<>());

        //4. Start conversation by hitting the first node
        String initialIntent = "/" + launchResult.get("initialIntent");
        MvcResult mvcResult = mockMvc.perform(
                        MockMvcRequestBuilders
                                .post("/chat/message")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"sender\": \""+ sessionId + "\", \"message\": \"" + initialIntent + "\", \"label\": \"TEST LABEL\"}")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();
        List<MessageContent> messageContent = serialization.deserializeListFromJson(mvcResult.getResponse().getContentAsString(), MessageContent.class);
        assertNotNull(messageContent);
        assertTrue(messageContent.size() == 2);
        assertTrue(messageContent.get(1).getButtons().size() == 1);
        checkStatusSessionIs(ChatbotSessionStatus.IN_PROGRESS, sessionId);

        //5. Hit the button and navigate to the intermediate node
        String buttonPayload = messageContent.get(1).getButtons().get(0).getPayload();
        mvcResult = mockMvc.perform(
                        MockMvcRequestBuilders
                                .post("/chat/message")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"sender\": \"" + sessionId + "\", \"message\": \""+ buttonPayload + "\", \"label\": \"Button payload\"}")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();
        messageContent = serialization.deserializeListFromJson(mvcResult.getResponse().getContentAsString(), MessageContent.class);
        assertNotNull(messageContent);
        assertTrue(messageContent.size() == 2);
        assertTrue(messageContent.get(1).getButtons().size() == 1);
        checkStatusSessionIs(ChatbotSessionStatus.IN_PROGRESS, sessionId);

        //6. hit the last button and go to the last node
        buttonPayload = messageContent.get(1).getButtons().get(0).getPayload();
        mvcResult = mockMvc.perform(
                        MockMvcRequestBuilders
                                .post("/chat/message")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"sender\": \"" + sessionId + "\", \"message\": \""+ buttonPayload + "\", \"label\": \"Button payload\"}")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();
        messageContent = serialization.deserializeListFromJson(mvcResult.getResponse().getContentAsString(), MessageContent.class);
        assertNotNull(messageContent);
        assertTrue(messageContent.size() == 3);
        assertEquals("/end_chat", messageContent.get(2).getText());

        //7. Now we check the status of the chatbot session
        checkStatusSessionIs(ChatbotSessionStatus.CLOSED, sessionId);
        checkStatusSessionReason(ChatbotSessionStatusReason.FINISHED_BY_USER, sessionId);
    }

    private void checkStatusSessionIs(ChatbotSessionStatus chatbotSessionStatus, String sessionId) {
        ChatbotSession session = chatbotSessionService.getById(sessionId);
        assertNotNull(session);
        assertEquals(chatbotSessionStatus, session.getStatus());
    }

    private void checkStatusSessionReason(ChatbotSessionStatusReason chatbotSessionStatusReason, String sessionId) {
        ChatbotSession session = chatbotSessionService.getById(sessionId);
        assertNotNull(session);
        assertEquals(chatbotSessionStatusReason, session.getStatusReason());
    }

    private RegistrationDescriptor createRegistrationDescriptor(ChatbotDescriptor chatbotDescriptor) {
        RegistrationDescriptor registrationDescriptor = new RegistrationDescriptor();
        registrationDescriptor.setChatbotId(chatbotDescriptor.getUrlId());
        registrationDescriptor.setCreateSessionSecret(chatbotDescriptor.getProperties().getCreateSessionSecret());
        registrationDescriptor.setLabel("Chatbot Test Label");
        registrationDescriptor.setInitialIntent("initial-node-6ecdb372-853d-7357-b7c1-3c4c5e8c195e");
        return registrationDescriptor;
    }

    //tests to register a session

    //tests running a chatbot session.

}
