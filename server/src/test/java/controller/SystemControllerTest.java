package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.services.Serialization;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
//@TestPropertySource(locations = "classpath:test.properties")
public class SystemControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private Serialization serialization;

    @Test
    public void testGetEnvironmentInfo() throws Exception {
        MvcResult mvcResult = mockMvc.perform(
                MockMvcRequestBuilders
                        .get("/system/info")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        Map<String, String> resultMap = serialization.deserializeFromJson( mvcResult.getResponse().getContentAsString(), Map.class);
        assertTrue( resultMap.containsKey("environment"));
        assertTrue( resultMap.containsKey("version"));
        assertTrue( resultMap.containsKey("name"));
        assertTrue( resultMap.containsKey("buildTime"));
        assertTrue( resultMap.containsKey("artifact"));
        assertEquals( "TEST", resultMap.get("environment"));
        assertEquals(5, resultMap.size());
    }
}
