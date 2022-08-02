package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import static org.junit.Assert.*;

import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
public class ChatbotSessionServiceTests {
    @Autowired
    private ChatbotService chatbotService;
    @Autowired
    private ChatbotSessionService chatbotSessionService;
    private Chatbot chatbot;
    private ChatbotSession chatbotSession;

    private final String TEST_TITLE = "TEST_TITLE";
    private final String TEST_CONTENT = "TEST_CONTENT";

    @Before
    public void setup() throws Exception{
        this.chatbot = new Chatbot();
        this.chatbot.setTitle(TEST_TITLE);
        this.chatbot.setContent(TEST_CONTENT);
        this.chatbotService.createChatbot(chatbot);
        this.chatbotSession = this.chatbotSessionBuilder();
        this.chatbotSessionService.createSession( this.chatbotSession );

    }

    @Test
    public void createChatbotTest()
    {
        assertEquals(ChatbotSessionStatus.CREATED, this.chatbotSession.getStatus());
        assertNull(this.chatbotSession.getStartTs());
        assertNull(this.chatbotSession.getLastInteractionTs());
        assertNull(this.chatbotSession.getFinishTs());
        assertNotNull(this.chatbotSession.getCreateTs());
        assertNotNull(this.chatbotSession.getId());
    }


    @Test
    public void createChatbotWhenSessionAlreadyExistsTest()
    {
        ChatbotException chatbotException = null;
        try {
            this.chatbotSessionService.createSession(this.chatbotSession);
        } catch (ChatbotException ex) {
            chatbotException = ex;
        }
        assertNotNull(chatbotException);
    }

    @Test
    public void finishSessionThatHasntStarted()
    {
        ChatbotException chatbotException = null;
        try {
            this.chatbotSessionService.finishSession(this.chatbotSession.getId(), ChatbotSessionStatusReason.FINISHED_BY_USER);
        } catch (ChatbotException ex) {
            chatbotException = ex;
        }
        assertNotNull(chatbotException);
    }


    @Test
    public void startSession() throws Exception
    {
        assertEquals(ChatbotSessionStatus.CREATED,  this.chatbotSession.getStatus());
        this.chatbotSessionService.startSession(this.chatbotSession.getId());
        this.chatbotSession = this.chatbotSessionService.getById(this.chatbotSession.getId());
        assertEquals(ChatbotSessionStatus.IN_PROGRESS,  this.chatbotSession.getStatus());
        assertNotNull(this.chatbotSession.getStartTs());
        assertNull(this.chatbotSession.getFinishTs());
    }



    @Test
    public void finishSession() throws Exception
    {
        assertEquals(ChatbotSessionStatus.CREATED,  this.chatbotSession.getStatus());
        this.chatbotSessionService.startSession(this.chatbotSession.getId());
        this.chatbotSessionService.finishSession(this.chatbotSession.getId(), ChatbotSessionStatusReason.FINISHED_BY_USER);
        this.chatbotSession = this.chatbotSessionService.getById(this.chatbotSession.getId());
        assertEquals(ChatbotSessionStatus.CLOSED,  this.chatbotSession.getStatus());
        assertNotNull(this.chatbotSession.getStartTs());
        assertNotNull(this.chatbotSession.getFinishTs());
    }

    @Test
    public void errorWhenFinishingSessionThatHasntStarted() throws Exception {
        ChatbotException chatbotException = null;
        try {
            assertEquals(ChatbotSessionStatus.CREATED, this.chatbotSession.getStatus());
            this.chatbotSessionService.finishSession(this.chatbotSession.getId(), ChatbotSessionStatusReason.FINISHED_BY_USER);
        } catch (ChatbotException ex) {
            chatbotException = ex;
        }
        assertNotNull(chatbotException);
    }

    @Test
    public void updateSession() throws Exception
    {
        assertEquals(ChatbotSessionStatus.CREATED,  this.chatbotSession.getStatus());
        this.chatbotSessionService.startSession(this.chatbotSession.getId());
        this.chatbotSessionService.updateSession(this.chatbotSession.getId(), "TEST", "TEST");

        this.chatbotSession = this.chatbotSessionService.getById(this.chatbotSession.getId());
        assertEquals(ChatbotSessionStatus.IN_PROGRESS,  this.chatbotSession.getStatus());
        assertNotNull(this.chatbotSession.getStartTs());
        assertNotNull(this.chatbotSession.getLastInteractionTs());
        assertNull(this.chatbotSession.getFinishTs());
    }

    @Test
    public void errorWhenTryingToUpdateSessionThatHasntStarted() throws Exception
    {
        ChatbotException chatbotException = null;
        try {
            assertEquals(ChatbotSessionStatus.CREATED, this.chatbotSession.getStatus());
            this.chatbotSessionService.updateSession(this.chatbotSession.getId(), "TEST", "TEST");
        } catch (ChatbotException ex) {
            chatbotException = ex;
        }
        assertNotNull(chatbotException);

    }








    private ChatbotSession chatbotSessionBuilder() {
        ChatbotSession chatbotSession = new ChatbotSession();
        chatbotSession.setChatbot(this.chatbot);
        return chatbotSession;
    }

}
