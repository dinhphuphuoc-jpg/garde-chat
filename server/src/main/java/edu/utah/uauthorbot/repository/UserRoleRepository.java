package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.User;
import edu.utah.uauthorbot.model.entities.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, String> {
    List<UserRole> findAllByUser(User user);
}