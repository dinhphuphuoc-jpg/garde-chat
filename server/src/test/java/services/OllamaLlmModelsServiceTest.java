package edu.utah.uauthorbot.services;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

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
public class OllamaLlmModelsServiceTest {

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
