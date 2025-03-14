package edu.utah.uauthorbot.config;

import edu.utah.uauthorbot.services.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AuditLogInterceptor implements org.springframework.web.servlet.HandlerInterceptor {
    private final AuditLogService auditLogService;

    public AuditLogInterceptor(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String endpoint = request.getRequestURI();
        if (endpointShouldBeIgnored(endpoint)) {
            return true;
        }
        String method = request.getMethod();
        String remoteAddress = request.getRemoteAddr();

        // Log authenticated user, if available (works with Spring Security)
        String username = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "Anonymous";
        auditLogService.log(method, endpoint, username, remoteAddress);
        return true; // Proceed with the request
    }

    /**
     * Determines whether a given endpoint should be ignored based on predefined ignored endpoints.
     * endpoints ignored are the chatexchange between users and the chatbot coordinator (session registry, launch, etc.).
     * The reason they are being ignored if because the chatbot already logs information e.g. transcript, etc..
     *
     * @param endpoint the endpoint to check
     * @return true if the endpoint matches any of the ignored endpoints, false otherwise
     */
    private boolean endpointShouldBeIgnored(String endpoint) {
        String[] ignoredEndpoints = {"/coordinator", "/chat", "/assets", ".js", ".css", ".htm", ".html", ".png", ".jpg", ".jpeg", ".ico"};
        for (String ignoredEndpoint : ignoredEndpoints) {
            if (endpoint.contains(ignoredEndpoint)) {
                return true;
            }
        }
        return false;
    }

}
