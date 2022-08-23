package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Request;
import edu.utah.uauthorbot.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UsersController {
    @Autowired
    private UserService userService;


    @GetMapping("")
    public ResponseEntity<List<Request>> getAll() {
        List<Request> users = userService.getAll();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Request> getById(@PathVariable("id") Integer id) {
        Request user = userService.getById(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping("")
    public ResponseEntity<String> add(@RequestBody Request request) {
        try {
            userService.saveNewUser(request);
            return ControllerUtils.generateSuccessStringResponse("User successfully registered");
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorStringResponse(ex);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable("id") Integer id, @RequestBody Request request) {
        try {
            userService.updateUser(id, request);
            return ControllerUtils.generateSuccessStringResponse("User successfully registered");
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorStringResponse(ex);
        }
    }

}
