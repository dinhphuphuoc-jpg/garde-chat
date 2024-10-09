//package edu.utah.uauthorbot.controller;
//
//import edu.utah.uauthorbot.helper.IntegrationTestHelper;
//import edu.utah.uauthorbot.model.Properties;
//import edu.utah.uauthorbot.model.SessionRegister;
//import edu.utah.uauthorbot.model.TwilioAccount;
//import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
//import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
//import edu.utah.uauthorbot.services.Serialization;
//import edu.utah.uauthorbot.services.TwilioService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.http.HttpStatus;
//import org.springframework.test.context.ActiveProfiles;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@AutoConfigureMockMvc
//@ActiveProfiles("test")
//@SpringBootTest(args = {"username=admin",
//        "password=secret123",
//        "title=testbottitle",
//        "urlId=testbot",
//        "openaiapikey=YOUR_OPENAI_API_KEY_HERE",
//        "twiliophonenumber=155544433222131799",
//        "twiliotoken=tokenshouldgoHere",
//        "twiliosid=sidshouldgohere",
//        "importfile=./src/test/resources/TestBotWithSlots.json"})
//public class BotCoordinatorControllerTest {
//
//    @Autowired
//    private Serialization serialization;
//    @Autowired
//    private IntegrationTestHelper integrationTestHelper;
//
//    @Autowired
//    private TwilioService twilioService;
//
//
//
//    // Declare constants
//    public static final String INITIAL_INTENT = "initial-node-6ecdb372-853d-7357-b7c1-3c4c5e8c195e";
//
//    @Test
//    public void testRegisterAndLaunchChatbotSession() throws Exception {
//        String sessionId = registerTestSession();
//        Thread.sleep( 65 * 1000 );
//        assertNotNull(sessionId);
//        assertFalse(sessionId.isBlank());
//
////        twilioService.findTwilioMessagesToSMSLaunch();
//
////        Map<String, Object> chatbotSession = launchChatbotSession(sessionId);
//    }
//
//    private String registerTestSession() throws Exception {
//        //Register chatbot session
//        RegistrationDescriptor registrationDescriptor = new RegistrationDescriptor();
//        registrationDescriptor.setChatbotId("testbot");
//        registrationDescriptor.setLabel("label");
//        registrationDescriptor.setSmsPhoneNumber("+18018976429");
//        registrationDescriptor.setCreateSessionSecret("secret");
//        registrationDescriptor.setAllowMappedTransitionInput(true);
//        registrationDescriptor.setOfferMappedTransitionsInputUtterance(true);
//        registrationDescriptor.setInitialData(new HashMap<>());
//        registrationDescriptor.setInitialIntent(INITIAL_INTENT);
//
//        String chatbotsResult = integrationTestHelper.makeHttpRequest("/coordinator/registerSession", "POST", registrationDescriptor, HttpStatus.OK, null);
//        Object chatbots = serialization.deserializeFromJson(chatbotsResult, Object.class);
//        assertNotNull(chatbotsResult);
//        assertTrue(chatbots instanceof Map);
//        Map<String, Object> session = (Map<String, Object>) chatbots;
//        assertTrue(session.containsKey("sessionId"));
//        String sessionId = (String) session.get("sessionId");
//        assertTrue(sessionId != null);
//        return sessionId;
//    }
//
//    private Map<String, Object> launchChatbotSession(String sessionId) throws Exception {
//        String sessionString = integrationTestHelper.makeHttpRequest("/coordinator/launch/" + sessionId, "GET", null, HttpStatus.OK, null);
//        Map<String, Object> lauchedSession = serialization.deserializeFromJson(sessionString, Map.class);
//        assertTrue(lauchedSession.containsKey("sessionId"));
//        assertEquals(INITIAL_INTENT, lauchedSession.get("initialIntent"));
//        return lauchedSession;
//    }
//
////    @Test
////    public void testCreateBot() throws Exception {
////        final String token = integrationTestHelper.login("admin", "secret123");
////        assertNotNull(token);
////        final String urlId = "SOMETESTURLID";
////        final String chatbotsResult = integrationTestHelper.makeHttpRequest("/bots/", "GET", null, HttpStatus.OK, token);
////        final List<ChatbotDescriptor> chatbots = serialization.deserializeListFromJson(chatbotsResult, ChatbotDescriptor.class);
////        assertEquals(1, chatbots.size());
////
////        this.createChatbot(urlId, token);
////
////        final String chatbotsResult2 = integrationTestHelper.makeHttpRequest("/bots/", "GET", null, HttpStatus.OK, token);
////        final List<ChatbotDescriptor> chatbots2 = serialization.deserializeListFromJson(chatbotsResult2, ChatbotDescriptor.class);
////        assertNotNull(chatbotsResult);
////        assertEquals(2, chatbots2.size());
////    }
////
////    @Test
////    public void testGetBot() throws Exception {
////        final String token = integrationTestHelper.login("admin", "secret123");
////        assertNotNull(token);
////        String urlId = "URLTESTID9875464654";
////        Long createdBotId = this.createChatbot(urlId, token);
////
////        String retrievedChatbotString = integrationTestHelper.makeHttpRequest("/bots/"+createdBotId, "GET", null, HttpStatus.OK, token);
////        ChatbotDescriptor retrievedChatbot = serialization.deserializeFromJson(retrievedChatbotString, ChatbotDescriptor.class);
////
////        assertEquals(createdBotId, retrievedChatbot.getId());
////        assertNull(retrievedChatbot.getOpenAiApiKey()); //make sure the open api key isn't exposed.
////        assertNotNull(retrievedChatbot.getProperties());
////        assertNotNull(retrievedChatbot.getTwilioAccount());
////
////        assertEquals(CHATBOT_TITLE, retrievedChatbot.getTitle());
////        assertEquals(urlId, retrievedChatbot.getUrlId());
////
////        TwilioAccount retrievedTwilioAccount = retrievedChatbot.getTwilioAccount();
////        assertEquals(TWILIO_ACCOUNT_SID, retrievedTwilioAccount.getAccountSid());
////        assertEquals(TWILIO_AUTH_TOKEN, retrievedTwilioAccount.getAuthToken());
////        assertEquals(TWILIO_PHONE_NUMBER, retrievedTwilioAccount.getPhoneNumber());
////
////        Properties retrievedProps = retrievedChatbot.getProperties();
////        SessionRegister retrievedSessionRegister = retrievedProps.getInitialSession();
////        assertEquals(INITIAL_INTENT, retrievedSessionRegister.getInitialIntent());
////        assertEquals(LABEL, retrievedSessionRegister.getLabel());
////        assertEquals(CHATBOT_DISPLAY_AVATAR, retrievedSessionRegister.getChatbotDisplayAvatar());
////        assertEquals(CHATBOT_DISPLAY_NAME, retrievedSessionRegister.getChatbotDisplayName());
////        assertEquals(USER_DISPLAY_AVATAR, retrievedSessionRegister.getUserDisplayAvatar());
////        assertEquals(USER_DISPLAY_NAME, retrievedSessionRegister.getUserDisplayName());
////        assertEquals(CALLBACK_URL, retrievedSessionRegister.getCallbackUrl());
////
////        assertEquals(CONTENT, retrievedChatbot.getContent());
////    }
////
////
////    private Long createChatbot(final String urlId, final String authenticationToken) throws Exception {
////        ChatbotDescriptor newBot = new ChatbotDescriptor();
////        newBot.setTitle(CHATBOT_TITLE);
////        newBot.setUrlId(urlId);
////        newBot.setOpenAiApiKey(OPEN_AI_API_KEY);
////
////        TwilioAccount twilioAccount = new TwilioAccount();
////        twilioAccount.setAccountSid(TWILIO_ACCOUNT_SID);
////        twilioAccount.setAuthToken(TWILIO_AUTH_TOKEN);
////        twilioAccount.setPhoneNumber(TWILIO_PHONE_NUMBER);
////        newBot.setTwilioAccount(twilioAccount);
////
////        SessionRegister sessionRegister = new SessionRegister();
////        sessionRegister.setInitialIntent(INITIAL_INTENT);
////        sessionRegister.setLabel(LABEL);
////        sessionRegister.setChatbotDisplayAvatar(CHATBOT_DISPLAY_AVATAR);
////        sessionRegister.setChatbotDisplayName(CHATBOT_DISPLAY_NAME);
////        sessionRegister.setUserDisplayAvatar(USER_DISPLAY_AVATAR);
////        sessionRegister.setUserDisplayName(USER_DISPLAY_NAME);
////        sessionRegister.setCallbackUrl(CALLBACK_URL);
////
////        Properties props = new Properties();
////        props.setInitialSession(sessionRegister);
////        props.setDataSlots(new ArrayList<>());
////        newBot.setProperties(props);
////
////        newBot.setChatNodes(new ArrayList<>());
////        newBot.setNodeTransitions(new ArrayList<>());
////        newBot.setUrlId(urlId);
////        newBot.setContent(CONTENT);
////
////        String createResult = integrationTestHelper.makeHttpRequest("/bots/", "POST", newBot, HttpStatus.CREATED, authenticationToken);
////        assertNotNull(createResult);
////        return Long.parseLong(createResult);
////    }
//
//
//}
