package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.helper.IntegrationTestHelper;
import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.SessionRegister;
import edu.utah.uauthorbot.model.TwilioAccount;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.services.Serialization;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@ActiveProfiles("test")
@SpringBootTest(args = {"username=admin",
        "password=secret123",
        "title=testbottitle",
        "urlId=testbot",
        "openaiapikey=YOUR_OPENAI_API_KEY_HERE",
        "twiliophonenumber=155544433222131799",
        "twiliotoken=tokenshouldgoHere",
        "twiliosid=sidshouldgohere",
        "importfile=./src/test/resources/TestBotWithSlots.json"})
public class AutorBotControllerTest {

    @Autowired
    private Serialization serialization;
    @Autowired
    private IntegrationTestHelper integrationTestHelper;


    // Declare constants
    public static final String CHATBOT_TITLE = "Mocked Bot";
    public static final String OPEN_AI_API_KEY = "abcd1234";
    public static final String TWILIO_ACCOUNT_SID = "ACxxxxxxxxxxxxxxxxxxxxxxxxxxxxx";
    public static final String TWILIO_AUTH_TOKEN = "a1b2c3d4e5f6";
    public static final String TWILIO_PHONE_NUMBER = "+1234567890";
    public static final String INITIAL_INTENT = "mockedIntent";
    public static final String LABEL = "mockedLabel";
    public static final String CHATBOT_DISPLAY_AVATAR = "http://avatar.example.com/bot.png";
    public static final String CHATBOT_DISPLAY_NAME = "Mocked Bot Name";
    public static final String USER_DISPLAY_AVATAR = "http://avatar.example.com/user.png";
    public static final String USER_DISPLAY_NAME = "Mocked User";
    public static final String CALLBACK_URL = "http://example.com/callback";
    public static final String CONTENT = "Mocked Content";

    @Test
    public void testGetGetBots() throws Exception {
        String httpResult = integrationTestHelper.makeHttpRequest("/system/info", "GET", null, HttpStatus.OK, "");
        assertNotNull(httpResult);

        final String token = integrationTestHelper.login("admin", "secret123");
        assertNotNull(token);

        //get the list of chatbots
        String chatbotsResult = integrationTestHelper.makeHttpRequest("/bots/", "GET", null, HttpStatus.OK, token);
        List<ChatbotDescriptor> chatbots = serialization.deserializeListFromJson(chatbotsResult, ChatbotDescriptor.class);
        assertNotNull(chatbotsResult);
        assertEquals(1, chatbots.size());
    }

    @Test
    public void testCreateBot() throws Exception {
        final String token = integrationTestHelper.login("admin", "secret123");
        assertNotNull(token);
        final String urlId = "SOMETESTURLID";
        final String chatbotsResult = integrationTestHelper.makeHttpRequest("/bots/", "GET", null, HttpStatus.OK, token);
        final List<ChatbotDescriptor> chatbots = serialization.deserializeListFromJson(chatbotsResult, ChatbotDescriptor.class);
        assertEquals(1, chatbots.size());

        this.createChatbot(urlId, token);

        final String chatbotsResult2 = integrationTestHelper.makeHttpRequest("/bots/", "GET", null, HttpStatus.OK, token);
        final List<ChatbotDescriptor> chatbots2 = serialization.deserializeListFromJson(chatbotsResult2, ChatbotDescriptor.class);
        assertNotNull(chatbotsResult);
        assertEquals(2, chatbots2.size());
    }

    @Test
    public void testGetBot() throws Exception {
        final String token = integrationTestHelper.login("admin", "secret123");
        assertNotNull(token);
        String urlId = "URLTESTID9875464654";
        Long createdBotId = this.createChatbot(urlId, token);

        String retrievedChatbotString = integrationTestHelper.makeHttpRequest("/bots/"+createdBotId, "GET", null, HttpStatus.OK, token);
        ChatbotDescriptor retrievedChatbot = serialization.deserializeFromJson(retrievedChatbotString, ChatbotDescriptor.class);

        assertEquals(createdBotId, retrievedChatbot.getId());
        assertNull(retrievedChatbot.getOpenAiApiKey()); //make sure the open api key isn't exposed.
        assertNotNull(retrievedChatbot.getProperties());
        assertNotNull(retrievedChatbot.getTwilioAccount());

        assertEquals(CHATBOT_TITLE, retrievedChatbot.getTitle());
        assertEquals(urlId, retrievedChatbot.getUrlId());

        TwilioAccount retrievedTwilioAccount = retrievedChatbot.getTwilioAccount();
        assertEquals(TWILIO_ACCOUNT_SID, retrievedTwilioAccount.getAccountSid());
        assertEquals(TWILIO_AUTH_TOKEN, retrievedTwilioAccount.getAuthToken());
        assertEquals(TWILIO_PHONE_NUMBER, retrievedTwilioAccount.getPhoneNumber());

        Properties retrievedProps = retrievedChatbot.getProperties();
        SessionRegister retrievedSessionRegister = retrievedProps.getInitialSession();
        assertEquals(INITIAL_INTENT, retrievedSessionRegister.getInitialIntent());
        assertEquals(LABEL, retrievedSessionRegister.getLabel());
        assertEquals(CHATBOT_DISPLAY_AVATAR, retrievedSessionRegister.getChatbotDisplayAvatar());
        assertEquals(CHATBOT_DISPLAY_NAME, retrievedSessionRegister.getChatbotDisplayName());
        assertEquals(USER_DISPLAY_AVATAR, retrievedSessionRegister.getUserDisplayAvatar());
        assertEquals(USER_DISPLAY_NAME, retrievedSessionRegister.getUserDisplayName());
        assertEquals(CALLBACK_URL, retrievedSessionRegister.getCallbackUrl());

        assertEquals(CONTENT, retrievedChatbot.getContent());
    }


    private Long createChatbot(final String urlId, final String authenticationToken) throws Exception {
        ChatbotDescriptor newBot = new ChatbotDescriptor();
        newBot.setTitle(CHATBOT_TITLE);
        newBot.setUrlId(urlId);
        newBot.setOpenAiApiKey(OPEN_AI_API_KEY);

        TwilioAccount twilioAccount = new TwilioAccount();
        twilioAccount.setAccountSid(TWILIO_ACCOUNT_SID);
        twilioAccount.setAuthToken(TWILIO_AUTH_TOKEN);
        twilioAccount.setPhoneNumber(TWILIO_PHONE_NUMBER);
        newBot.setTwilioAccount(twilioAccount);

        SessionRegister sessionRegister = new SessionRegister();
        sessionRegister.setInitialIntent(INITIAL_INTENT);
        sessionRegister.setLabel(LABEL);
        sessionRegister.setChatbotDisplayAvatar(CHATBOT_DISPLAY_AVATAR);
        sessionRegister.setChatbotDisplayName(CHATBOT_DISPLAY_NAME);
        sessionRegister.setUserDisplayAvatar(USER_DISPLAY_AVATAR);
        sessionRegister.setUserDisplayName(USER_DISPLAY_NAME);
        sessionRegister.setCallbackUrl(CALLBACK_URL);

        Properties props = new Properties();
        props.setInitialSession(sessionRegister);
        props.setDataSlots(new ArrayList<>());
        newBot.setProperties(props);

        newBot.setChatNodes(new ArrayList<>());
        newBot.setNodeTransitions(new ArrayList<>());
        newBot.setUrlId(urlId);
        newBot.setContent(CONTENT);

        String createResult = integrationTestHelper.makeHttpRequest("/bots/", "POST", newBot, HttpStatus.CREATED, authenticationToken);
        assertNotNull(createResult);
        return Long.parseLong(createResult);
    }


}
