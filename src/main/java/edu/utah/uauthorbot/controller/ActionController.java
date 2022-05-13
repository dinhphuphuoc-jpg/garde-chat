package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.actions.ActionResponse;
import edu.utah.uauthorbot.model.actions.RegisteredAction;
import edu.utah.uauthorbot.model.actions.Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/action")
public class ActionController {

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
        System.out.println(actionRequest);
        return null;
    }
}
