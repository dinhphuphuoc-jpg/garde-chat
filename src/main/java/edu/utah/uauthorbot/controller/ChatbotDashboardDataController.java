package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.services.ChatbotDashboardDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
public class ChatbotDashboardDataController {
    private final ChatbotDashboardDataService chatbotDashboardDataService;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public ChatbotDashboardDataController(ChatbotDashboardDataService chatbotDashboardDataService) {
        this.chatbotDashboardDataService = chatbotDashboardDataService;
    }

    /**
     * Endpoint to get aggregated session count by date for all chatbots
     * Used by admin dashboard
     * Access control: Requires ADMIN role (enforced by Spring Security)
     */
    @GetMapping("/sessions/count-by-date")
    public ResponseEntity<List<Map<String, Object>>> getSessionCountByDate() {
        return new ResponseEntity<>(this.chatbotDashboardDataService.getChatbotSessionCountByDate(), HttpStatus.OK);
    }

    /**
     * Endpoint to get aggregated session count by date for chatbots owned by the current user
     * Used by author dashboard
     * Access control: Requires USER or ADMIN role (enforced by Spring Security)
     */
    @GetMapping("/sessions/count-by-date/author")
    public ResponseEntity<List<Map<String, Object>>> getSessionCountByDateForAuthor() {
        logger.info("Endpoint hit: /dashboard/sessions/count-by-date/author");
        List<Map<String, Object>> result = this.chatbotDashboardDataService.getChatbotSessionCountByDateForAuthor();
        logger.info("Result from service: " + result);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
