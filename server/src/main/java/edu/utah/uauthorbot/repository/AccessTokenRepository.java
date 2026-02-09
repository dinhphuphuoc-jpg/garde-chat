package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.AccessToken;
import edu.utah.uauthorbot.model.entities.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface AccessTokenRepository extends CrudRepository<AccessToken, String> {
    List<AccessToken> findAllByExpiresAtTsBefore(long expiredBefore);
    Optional<AccessToken> findByUser(User user);
}

