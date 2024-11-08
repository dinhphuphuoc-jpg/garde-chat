package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.UserDescriptor;
import edu.utah.uauthorbot.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/user")
public class UsersController {
    private final UserService userService;

    public UsersController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public ResponseEntity<List<UserDescriptor>> getAll() {
        List<UserDescriptor> users = userService.getAll();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDescriptor> getById(@PathVariable("id") Integer id) {
        UserDescriptor user = userService.getById(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/")
    public ResponseEntity<Map<String, Object>> add(@RequestBody UserDescriptor userDescriptor) {
        try {
            userService.saveNewUser(userDescriptor);
            return ControllerUtils.generateSuccessResponse("User successfully registered");
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable("id") Integer id, @RequestBody UserDescriptor userDescriptor) {
        try {
            userService.updateUser(id, userDescriptor);
            return ControllerUtils.generateSuccessResponse("User successfully updated");
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }

    @PutMapping("/{id}/custodianset/")
    public ResponseEntity<Map<String, Object>> update(@PathVariable("id") Integer id, @RequestBody Set<Long> custodianshipSet) {
        try {
            userService.updateUserCustodianshipSet(id, custodianshipSet);
            return ControllerUtils.generateSuccessResponse("User custodianship set successfully updated");
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }


    @PutMapping("/{id}/newPassword/")
    public ResponseEntity<Map<String, Object>> update(@PathVariable("id") Integer id, @RequestBody Map<String, String> request) {
        try {
            userService.changeUserPassword(id, request.get("newPassword"));
            return ControllerUtils.generateSuccessResponse("User password successfully updated");
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }


}
