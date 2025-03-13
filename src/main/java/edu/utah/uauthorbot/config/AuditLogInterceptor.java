package edu.utah.uauthorbot.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;


@Component
public class AuditLogInterceptor implements org.springframework.web.servlet.HandlerInterceptor {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
//        String endpoint = request.getRequestURI();
//        if (endpointShouldBeIgnored(endpoint)) {
//            return true;
//        }
//
//        String method = request.getMethod();
//        String remoteAddress = request.getRemoteAddr();
//
//
//
//        // Log authenticated user, if available (works with Spring Security)
//        String username = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "Anonymous";
//
//        logger.info("Audit log: {} - {} - User: {} - IP: {} - sessionId: {}", method, endpoint, username, remoteAddress);

        return true; // Proceed with the request
    }

    private boolean endpointShouldBeIgnored(String endpoint) {
        String[] ignoredEndpoints = {"/refreshToken"};
        for (String ignoredEndpoint : ignoredEndpoints) {
            if (endpoint.contains(ignoredEndpoint)) {
                return true;
            }
        }
        return false;
    }

}
