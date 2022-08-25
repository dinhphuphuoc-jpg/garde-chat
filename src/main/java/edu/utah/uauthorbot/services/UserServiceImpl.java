package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.UserDescriptor;
import edu.utah.uauthorbot.model.entities.User;
import edu.utah.uauthorbot.model.entities.UserRole;
import edu.utah.uauthorbot.model.enums.Role;
import edu.utah.uauthorbot.repository.UserRepository;
import edu.utah.uauthorbot.repository.UserRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService{

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserRoleRepository userRoleRepository;

    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public List<UserDescriptor> getAll() {
        List<User> users = userRepository.findAll();
        List<UserDescriptor> usersReturn = new ArrayList<>();

        users.forEach( user -> {
            UserDescriptor userDescriptor = new UserDescriptor();
            userDescriptor.setId(user.getId());
            userDescriptor.setUserName(user.getUserName());
            userDescriptor.setEnabled(user.isEnabled());
            userDescriptor.setRoles(user.getUserRoles().stream().map(r -> r.getRole().name()).collect(Collectors.toSet()));
            usersReturn.add(userDescriptor);
        });
        return usersReturn;
    }

    @Override
    public UserDescriptor getById(Integer id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (!optionalUser.isPresent())
            return null;
        User user = optionalUser.get();
        UserDescriptor returnUser = new UserDescriptor();
        returnUser.setId(user.getId());
        returnUser.setUserName(user.getUserName());
        returnUser.setEnabled(user.isEnabled());
        returnUser.setRoles(user.getUserRoles().stream().map(r -> r.getRole().name()).collect(Collectors.toSet()));
        return returnUser;
    }


    @Override
    public void saveFirstUserFromSignUp(UserDescriptor userDescriptor) throws ChatbotException{
        if (userRepository.findAll().stream().findAny().isPresent()) {
            throw new ChatbotException (ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_SIGNUP_UNAVAILABLE);
        }
        userDescriptor.getRoles().add(Role.ROLE_ADMIN.name());
        this.saveNewUser(userDescriptor);
    }


    @Override
    public void saveNewUser(UserDescriptor userDescriptor) throws ChatbotException{
        if (userRepository.findByUserName(userDescriptor.getUserName()).isPresent()) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_ALREADY_EXISTS);
        }

        User user = new User();
        user.setUserName(userDescriptor.getUserName());
        user.setUserPass(passwordEncoder.encode(userDescriptor.getUserPwd()));
        user.setEnabled(true); //when a new users is created is always active

        user.setUserRoles(userDescriptor.getRoles().stream().map(r -> {
            UserRole userRole = new UserRole();
            userRole.setRole(Role.valueOf(r));
            return userRole;
        }).collect(Collectors.toSet()));

        userRepository.save(user);
    }

    @Override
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

    @Override
    public void changeUserPassword(Integer id, String newPassword) throws ChatbotException{
        try {
            User user = this.userRepository.findById(id).get();
            user.setUserPass(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        } catch (Exception ex) {
            logger.error("problem changing user password.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_ERROR_CHANGE_PASSWORD);
        }
    }


    /***
     * Updates a user, but does not touch the password, neither username. to update password use method changeUserPassword
     * @param id
     * @param userDescriptor
     * @throws ChatbotException
     */
    @Override
    public void updateUser(Integer id, UserDescriptor userDescriptor) throws ChatbotException{
        try {
            User user = this.userRepository.findById(id).get();
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = ((org.springframework.security.core.userdetails.User) authentication.getPrincipal()).getUsername();

            if (username.equals(user.getUserName())) {
                throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_YOU_CANT_CHANGE_OWN_USER);
            }

            List<UserRole> userRoles = this.userRoleRepository.findAllByUser(user);
            this.userRoleRepository.deleteAllInBatch(userRoles);

            user.setUserRoles(userDescriptor.getRoles().stream().map(r -> {
                UserRole userRole = new UserRole();
                userRole.setRole(Role.valueOf(r));
                return userRole;
            }).collect(Collectors.toSet()));
            user.setEnabled(userDescriptor.isEnabled());

            userRepository.save(user);
        } catch (Exception ex) {
            logger.error("problem updating user.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_ERROR_USER_NOT_FOUND);
        }
    }

}