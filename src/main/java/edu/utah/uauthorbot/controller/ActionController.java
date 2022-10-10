package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.model.actions.*;
import edu.utah.uauthorbot.services.ActionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/coordinator")
public class ActionController {

    @Autowired
    private ActionService actionService;

    @Value("${uauthorbot.coordinator-rasa-secret}")
    private String coordinatorRasaSecret;


    /**
     * The main entry point
     *
     * @return info about the action server
     */
    @GetMapping("/{coordinatorRasaSecret}/action/")
    public String home(@PathVariable("coordinatorRasaSecret") String coordinatorRasaSecret) {
        return "Rasa action server is up and running";
    }

    /**
     * Ping endpoint to check if the server is running and well.
     *
     * @return status of action server
     */
    @GetMapping("/{coordinatorRasaSecret}/action/health")
    public Status health(@PathVariable("coordinatorRasaSecret") String coordinatorRasaSecret) {
        return new Status("ok");
    }

    /**
     * List all registered actions.
     *
     * @return
     */
    @GetMapping("/{coordinatorRasaSecret}/action/actions")
    public List<RegisteredAction> actions(@PathVariable("coordinatorRasaSecret") String coordinatorRasaSecret) {
        return new ArrayList<>();
//        return rasaActionExecutor.getRegisteredActionNames().stream().map(actionName -> new RegisteredAction((actionName))).collect(Collectors.toList());
    }

    @PostMapping("/{coordinatorRasaSecret}/action/webhook")
    public ResponseEntity<ActionResponse> webhook(@RequestBody ActionRequest actionRequest, @PathVariable("coordinatorRasaSecret") String coordinatorRasaSecret) {
        if (!this.coordinatorRasaSecret.equals(coordinatorRasaSecret)) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return new ResponseEntity<>(actionService.runAction(actionRequest), HttpStatus.OK);
    }
}
