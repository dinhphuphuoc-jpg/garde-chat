package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.Request;
import edu.utah.uauthorbot.model.entities.UserRole;
import edu.utah.uauthorbot.model.entities.User;
import edu.utah.uauthorbot.model.enums.Role;
import edu.utah.uauthorbot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserAuthService implements UserDetailsService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUserName(username).get();

        List<UserRole> userUserRoles = user.getUserRoles().stream().collect(Collectors.toList());

        List<GrantedAuthority> grantedAuthorities = userUserRoles.stream().map(r -> {
            return new SimpleGrantedAuthority(r.getRole().name());
        }).collect(Collectors.toList());

        return new org.springframework.security.core.userdetails.User(username, user.getUserPass(), grantedAuthorities);
    }


    public void saveFirstUserFromSignUp(Request request) throws ChatbotException{
        if (userRepository.findAll().stream().findAny().isPresent()) {
            throw new ChatbotException (ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_SIGNUP_UNAVAILABLE);
        }
        request.getRoles().add(Role.ROLE_ADMIN.name());
        this.saveUser(request);
    }


    public void saveUser(Request request) throws ChatbotException{
        if (userRepository.findByUserName(request.getUserName()).isPresent()) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_ALREADY_EXISTS);
        }

        User user = new User();
        user.setUserName(request.getUserName());
        user.setUserPass(passwordEncoder.encode(request.getUserPwd()));

        user.setUserRoles(request.getRoles().stream().map(r -> {
            UserRole userRole = new UserRole();
            userRole.setRole(Role.valueOf(r));
            return userRole;
        }).collect(Collectors.toSet()));

        userRepository.save(user);
    }

    public void changeUserPassword(String newPassword) throws ChatbotException{
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = ((org.springframework.security.core.userdetails.User) authentication.getPrincipal()).getUsername();
            User user = this.userRepository.findByUserName(username).get();
            user.setUserPass(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        } catch (Exception ex) {
            logger.error("problem changing user password.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_ERROR_CHANGE_PASSWORD);
        }
    }

}