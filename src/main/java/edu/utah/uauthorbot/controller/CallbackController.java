package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.actions.ActionResponse;
import edu.utah.uauthorbot.model.actions.RegisteredAction;
import edu.utah.uauthorbot.model.actions.Status;
import edu.utah.uauthorbot.services.ActionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201", "http://155.101.208.160:4201", "http://155.101.208.160:4200", "http://emersonu.xgubo.com:8080" })
@RequestMapping("/callback")
public class CallbackController {

    @PostMapping("/test")
    public void actions(Map<String, Object> payload) {
        System.out.println("Payload Recieved");
    }

}
