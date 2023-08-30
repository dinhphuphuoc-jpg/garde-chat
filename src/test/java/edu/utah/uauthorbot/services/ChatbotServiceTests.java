package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
public class ChatbotServiceTests {
    @Autowired
    private ChatbotService chatbotService;
    private ChatbotDescriptor chatbotDescriptor;

    private final String TEST_TITLE = "TEST_TITLE";
    private final String TEST_CONTENT = "TEST_CONTENT";

    @Before
    public void setup() {
        this.chatbotDescriptor = new ChatbotDescriptor();
        this.chatbotDescriptor.setTitle(TEST_TITLE);
        this.chatbotDescriptor.setContent(TEST_CONTENT);
        try {
            this.chatbotService.createChatbot(chatbotDescriptor);
        } catch (Exception ex) {

        }
    }

    @Test
    public void createChatbotTest() {
        Assert.isTrue(this.chatbotDescriptor.getId() > 0 );
    }



}
