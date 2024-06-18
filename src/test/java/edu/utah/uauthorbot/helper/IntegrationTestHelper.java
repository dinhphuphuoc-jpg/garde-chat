package edu.utah.uauthorbot.helper;

import edu.utah.uauthorbot.model.Response;
import edu.utah.uauthorbot.model.descriptors.UserDescriptor;
import edu.utah.uauthorbot.services.Serialization;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Map;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Component
public class IntegrationTestHelper {

    private MockMvc mockMvc;
    private Serialization serialization;

    public IntegrationTestHelper(MockMvc mockMvc,
    Serialization serialization) {
        this.mockMvc = mockMvc;
        this.serialization = serialization;
    }

    public String makeHttpRequest(String url, String method, Object payload, HttpStatus expectedStatus, String jwtToken) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String jsonPayload = mapper.writeValueAsString(payload);

        MvcResult result = null;
        String token = jwtToken == null || jwtToken.isBlank()? "" : "HTTP_TOKEN " + jwtToken;

        if (method.equals("POST")) {
            result = this.mockMvc.perform(MockMvcRequestBuilders.post(url)
                            .header("Authorization", token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonPayload)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().is(expectedStatus.value()))
                    .andReturn();
        } else if (method.equals("GET")) {
            result = this.mockMvc.perform(MockMvcRequestBuilders.get(url)
                            .header("Authorization", token)
                            .accept(MediaType.APPLICATION_JSON))
//                    .andExpect(status().is(expectedStatus.value()))
                    .andReturn();
        } else if (method.equals("PUT")) {
            result = this.mockMvc.perform(MockMvcRequestBuilders.put(url)
                            .header("Authorization", token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonPayload)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().is(expectedStatus.value()))
                    .andReturn();
        } else if (method.equals("DELETE")) {
            result = this.mockMvc.perform(MockMvcRequestBuilders.delete(url)
                            .header("Authorization", token)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().is(expectedStatus.value()))
                    .andReturn();
        }

        return result.getResponse().getContentAsString();
    }

    public String login(String username, String password) throws Exception {
        UserDescriptor userDescriptor = new UserDescriptor();
        userDescriptor.setUserName(username);
        userDescriptor.setUserPwd(password);
        String requestResult = this.makeHttpRequest("/signin", "POST", userDescriptor, HttpStatus.OK, "");
        Response response = serialization.deserializeFromJson(requestResult, Response.class);
        return response.getToken();
    }

}