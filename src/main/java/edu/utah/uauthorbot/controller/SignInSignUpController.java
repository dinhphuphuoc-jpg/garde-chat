package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.security.DisabledUserException;
import edu.utah.uauthorbot.exceptions.security.InvalidUserCredentialsException;
import edu.utah.uauthorbot.model.Response;
import edu.utah.uauthorbot.model.descriptors.UserDescriptor;
import edu.utah.uauthorbot.services.UserService;
import edu.utah.uauthorbot.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
public class SignInSignUpController {

    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    public SignInSignUpController(JwtUtil jwtUtil, UserService userService, AuthenticationManager authenticationManager) {
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/signin/")
    public ResponseEntity<Response> generateJwtToken(@RequestBody UserDescriptor userDescriptor) {
        Authentication authentication = null;
        try {
            authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(userDescriptor.getUserName(), userDescriptor.getUserPwd()));
        } catch (DisabledException e) {
            pauseThread4Seconds();
            throw new DisabledUserException("User Inactive");
        } catch (BadCredentialsException e) {
            pauseThread4Seconds();
            throw new InvalidUserCredentialsException("Invalid Credentials");
        } catch (Exception e) {
            pauseThread4Seconds();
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

    private void pauseThread4Seconds() {
        try {
            Thread.sleep(4000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    @PostMapping("/refreshToken/")
    public ResponseEntity<Response> refreshJwtToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        User user = (User) authentication.getPrincipal();
        Set<String> roles = user.getAuthorities().stream().map(r -> r.getAuthority()).collect(Collectors.toSet());

        String token = jwtUtil.generateToken(authentication);

        Response response = new Response();
        response.setToken(token);
        response.setRoles(roles.stream().collect(Collectors.toList()));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PostMapping("/signup/")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody UserDescriptor userDescriptor) {
        try {
            userService.saveFirstUserFromSignUp(userDescriptor);
            return ControllerUtils.generateSuccessResponse("User successfully registered");
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }

    @PostMapping("/changePassword/")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody Map<String, String> request) {
        try {
            userService.changeUserPassword(request.get("newPassword"));
            return ControllerUtils.generateSuccessResponse("Password changed successfully");
        } catch (ChatbotException ex) {
            return ControllerUtils.generateErrorResponse(ex);
        }
    }


}