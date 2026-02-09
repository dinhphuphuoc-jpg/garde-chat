package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.JwtUtil;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.entities.AccessToken;
import edu.utah.uauthorbot.model.entities.User;
import edu.utah.uauthorbot.repository.AccessTokenRepository;
import edu.utah.uauthorbot.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AccessTokenService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final JwtUtil jwtUtil;
    private final AccessTokenRepository accessTokenRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;
    private final ChatbotCustodianService chatbotCustodianService;

    public AccessTokenService(JwtUtil jwtUtil, AccessTokenRepository accessTokenRepository, UserRepository userRepository, EntityManager entityManager, ChatbotCustodianService chatbotCustodianService) {
        this.jwtUtil = jwtUtil;
        this.accessTokenRepository = accessTokenRepository;
        this.userRepository = userRepository;
        this.entityManager = entityManager;
        this.chatbotCustodianService = chatbotCustodianService;
    }

    /**
     * Creates and saves a new access token for a specified user. If the user is not found,
     * a {@code ChatbotException} is thrown.
     *
     * @param token the token string that will be associated with the created access token
     * @return the created and saved {@code AccessToken} instance
     * @throws ChatbotException if the user is not found or the token is determined to be expired
     */
    @Transactional
    public AccessToken create(String token) throws ChatbotException {
        String username = jwtUtil.getUserName(token);
        User user = userRepository.findByUserName(username).orElse(null);
        if (user == null) {
            logger.warn("User not found.");
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_ERROR_USER_NOT_FOUND);
        }

        //delete any token for this user if it exists
        this.delete(username);
        entityManager.flush();

        Instant expiresAt = findExpireTsIfTokenIsNotAlreadyExpired(token);
        AccessToken accessToken = new AccessToken(UUID.randomUUID().toString(), user, token, expiresAt);
        return accessTokenRepository.save(accessToken);
    }

    /**
     * Updates the access token for a specified user. If the user does not have an existing token,
     * a new one is created and persisted. If the user is not found in the repository, an exception is thrown.
     *
     * @param token the new access token to be set for the user
     * @throws ChatbotException if the user is not found or the token is expired
     */
    public void update(String token) throws ChatbotException {
        String username = jwtUtil.getUserName(token);
        User user = userRepository.findByUserName(username).orElse(null);
        if (user == null) {
            logger.warn("User not found.");
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_ERROR_USER_NOT_FOUND);
        }

        Instant expiresAt = findExpireTsIfTokenIsNotAlreadyExpired(token);
        AccessToken accessToken = accessTokenRepository.findByUser(user).orElse(null);
        if (accessToken == null) {
            accessToken = new AccessToken(UUID.randomUUID().toString(), user, token, expiresAt);
        } else {
            accessToken.setToken(token);
            accessToken.setExpiresAtTs(expiresAt);
        }
        accessTokenRepository.save(accessToken);
    }

    /**
     * Validates if a provided JWT token is not expired and retrieves its expiration timestamp.
     * If the token is already expired, a {@link ChatbotException} is thrown.
     *
     * @param token the JWT token to validate and retrieve the expiration timestamp from
     * @return the expiration timestamp of the token as an {@code Instant}
     * @throws ChatbotException if the token is expired
     */
    private Instant findExpireTsIfTokenIsNotAlreadyExpired(String token) throws ChatbotException {
        Instant expiresAt = jwtUtil.getExpirationDateFromToken(token).toInstant();
        if (expiresAt.isBefore(Instant.now())) {
            logger.warn("Access token expired.");
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_ACCESS_TOKEN_EXPIRED);
        }
        return expiresAt;
    }

    private boolean isTokenExpired(String token) throws ChatbotException {
        Instant expiresAt = findExpireTsIfTokenIsNotAlreadyExpired(token);
        return expiresAt.isBefore(Instant.now());
    }


    public boolean isAccessTokenValidAndWhiteListed(String token) throws ChatbotException {
        String username = jwtUtil.getUserName(token);
        AccessToken accessToken = accessTokenRepository.findByUser(userRepository.findByUserName(username).orElse(null)).orElse(null);
        if (accessToken == null || !accessToken.getToken().equals(token)) {
            return false;
        }

        if (isTokenExpired(token)) {
            return false;
        }
        return true;
    }

    /**
     * Deletes the access token associated with the specified username.
     *
     * @param username the username of the user whose access token is to be deleted
     * @return {@code true} if the access token was successfully deleted, {@code false} if the user or access token was not found
     */
    public boolean delete(String username) {
        User user = userRepository.findByUserName(username).orElse(null);
        if (user == null) {
            logger.warn("User not found.");
            return false;
        }

        AccessToken accessToken = accessTokenRepository.findByUser(user).orElse(null);
        if (accessToken == null) {
            logger.warn("Access token not found for user: {}", username);
            return false;
        }
        accessTokenRepository.delete(accessToken);
        return true;
    }


    @Transactional
    @Scheduled(cron = "0 0/1 * * * ?")
    public void deleteExpiredTokens() {
        Instant now = Instant.now();
        List<AccessToken> expiredTokens = accessTokenRepository.findAllByExpiresAtTsBefore(now.toEpochMilli());
        logger.info("Deleting {} expired tokens.", expiredTokens.size());
        expiredTokens.forEach((accessToken) -> {
            String username = accessToken.getUser().getUserName();
            chatbotCustodianService.releaseEditLocksByUser(username);
            accessTokenRepository.delete(accessToken);
        });
    }


}
