package edu.utah.uauthorbot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/callback")
public class CallbackController {

    @PostMapping("/test")
    public void actions(@RequestBody Map<String, Object> payload) throws Exception {

        //Creating the ObjectMapper object
        ObjectMapper mapper = new ObjectMapper();
        //Converting the Object to JSONString
        String jsonString = mapper.writeValueAsString(payload);
        System.out.println("Payload Received");
        System.out.println(jsonString);

    }

}
