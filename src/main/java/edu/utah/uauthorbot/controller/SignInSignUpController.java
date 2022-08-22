package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.security.DisabledUserException;
import edu.utah.uauthorbot.exceptions.security.InvalidUserCredentialsException;
import edu.utah.uauthorbot.model.Request;
import edu.utah.uauthorbot.model.Response;
import edu.utah.uauthorbot.services.UserAuthService;
import edu.utah.uauthorbot.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
public class SignInSignUpController {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserAuthService userAuthService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/signin")
    public ResponseEntity<Response> generateJwtToken(@RequestBody Request request) {
        Authentication authentication = null;
        try {
            authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(request.getUserName(), request.getUserPwd()));
        } catch (DisabledException e) {
            throw new DisabledUserException("User Inactive");
        } catch (BadCredentialsException e) {
            throw new InvalidUserCredentialsException("Invalid Credentials");
        }

        User user = (User) authentication.getPrincipal();
        Set<String> roles = user.getAuthorities().stream().map(r -> r.getAuthority()).collect(Collectors.toSet());

        String token = jwtUtil.generateToken(authentication);

        Response response = new Response();
        response.setToken(token);
        response.setRoles(roles.stream().collect(Collectors.toList()));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody Request request) {
        try {
            userAuthService.saveFirstUserFromSignUp(request);
            return ControllerUtils.generateSuccessStringResponse("User successfully registered");
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorStringResponse(ex);
        }
    }

    @PostMapping("/changePassword")
    public ResponseEntity<String> signup(@RequestBody Map<String, String> request) {
        try {
            userAuthService.changeUserPassword(request.get("newPassword"));
            return ControllerUtils.generateSuccessStringResponse("Password changed successfully");
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorStringResponse(ex);
        }
    }


}