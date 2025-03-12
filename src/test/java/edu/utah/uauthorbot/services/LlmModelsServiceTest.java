package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.MessageContent;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.LlmModelsDescriptor;
import edu.utah.uauthorbot.model.descriptors.RegistrationDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import org.junit.Ignore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** THIS TEST IS COMMENTED OUT BECAUSE IT TESTS THE LLM NODES AND CREATES CONTENT ON OPEN AI.
 * TO RUN THIS TEST, YOU NEED TO UNCOMMENT THIS CODE AND ADD AN OpenAI api key */

//@SpringBootTest(args = {"username=admin",
//        "password=secret123",
//        "title=testbottitle",
//        "urlId=testbot",
//        "openaiapikey=YOUR_OPENAI_API_KEY_HERE",
//        "importfile=./src/test/resources/TestBot.json"})
//@SpringBootTest
@ActiveProfiles("test")
public class LlmModelsServiceTest  {

//    @Autowired
//    private CoordinatorService coordinatorService;
//
//    @Autowired
//    private ChatbotService chatbotService;
//
//    @Autowired
//    private LlmModelsService llmModelsService;
//
//    @Autowired
//    private Serialization serialization;

    @Test
    public void retrieveLLMTest() throws Exception {
        assertTrue(true);

//        assertNotNull(llmModelsService.getLlmModels());
//        //1. verify the bot is loaded
//        String chatbotId = chatbotService.getChatbotIdByUrlId("testbot");
//        ChatbotDescriptor chatbotDescriptor = chatbotService.getChatbotById(chatbotId, false);
//        assertNotNull(chatbotDescriptor);
//        assertEquals("testbottitle", chatbotDescriptor.getTitle());
//        assertTrue(chatbotDescriptor.getChatNodes().size() >0);
//        assertTrue(chatbotDescriptor.getNodeTransitions().size() >0);

    }


}
