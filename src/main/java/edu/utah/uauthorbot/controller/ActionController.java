package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.model.actions.*;
import edu.utah.uauthorbot.model.events.Event;
import edu.utah.uauthorbot.model.events.FollowUpEvent;
import edu.utah.uauthorbot.services.ActionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201", "http://155.101.208.160:4201", "http://155.101.208.160:4200", "http://emersonu.xgubo.com:8080", "http://emersonu.xgubo.com:4201", "http://emersonu.xgubo.com:4200" })
@RequestMapping("/action")
public class ActionController {

    @Autowired
    private ActionService actionService;

    /**
     * The main entry point
     *
     * @return info about the action server
     */
    @GetMapping("/")
    public String home() {
        return "Rasa action server is up and running";
    }

    /**
     * Ping endpoint to check if the server is running and well.
     *
     * @return status of action server
     */
    @GetMapping("/health")
    public Status health() {
        return new Status("ok");
    }

    /**
     * List all registered actions.
     *
     * @return
     */
    @GetMapping("/actions")
    public List<RegisteredAction> actions() {
        return new ArrayList<>();
//        return rasaActionExecutor.getRegisteredActionNames().stream().map(actionName -> new RegisteredAction((actionName))).collect(Collectors.toList());
    }

    @PostMapping("/webhook")
    public ActionResponse webhook(@RequestBody ActionRequest actionRequest) {
        return actionService.runAction(actionRequest);
    }
}
