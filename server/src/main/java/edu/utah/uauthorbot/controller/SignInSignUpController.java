package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.JwtUtil;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.security.DisabledUserException;
import edu.utah.uauthorbot.exceptions.security.InvalidUserCredentialsException;
import edu.utah.uauthorbot.model.Response;
import edu.utah.uauthorbot.model.descriptors.UserDescriptor;
import edu.utah.uauthorbot.services.AccessTokenService;
import edu.utah.uauthorbot.services.ChatbotCustodianService;
import edu.utah.uauthorbot.services.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
public class SignInSignUpController {

    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final AccessTokenService accessTokenService;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ChatbotCustodianService chatbotCustodianService;

    public SignInSignUpController(JwtUtil jwtUtil, UserService userService, AuthenticationManager authenticationManager, AccessTokenService accessTokenService, ChatbotCustodianService chatbotCustodianService) {
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.accessTokenService = accessTokenService;
        this.chatbotCustodianService = chatbotCustodianService;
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
        try {
            accessTokenService.create(token);
        } catch (ChatbotException e) {
            logger.error("Failed to create access token for user: {}", user.getUsername(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/logout/")
    public ResponseEntity<Void> logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
       final String token = authorization.substring("HTTP_TOKEN".length() + 1);
        final String username = jwtUtil.getUserName(token);

        try {
            accessTokenService.delete(username);
            chatbotCustodianService.releaseEditLocksByUser(username);
        } catch (Exception e) {
            logger.error("Failed to logout and delete access token for user: {}", username, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return ResponseEntity.noContent().build();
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

        try {
            accessTokenService.update(token);
        } catch (ChatbotException e) {
            logger.error("Failed to update access token for user: {}", user.getUsername(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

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