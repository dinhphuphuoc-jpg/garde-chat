package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.UserDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotCustodian;
import edu.utah.uauthorbot.model.entities.User;
import edu.utah.uauthorbot.model.entities.UserRole;
import edu.utah.uauthorbot.model.enums.Role;
import edu.utah.uauthorbot.repository.ChatbotCustodianRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.UserRepository;
import edu.utah.uauthorbot.repository.UserRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final ChatbotRepository chatbotRepository;
    private final ChatbotCustodianRepository chatbotCustodianRepository;

    public UserService(
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            ChatbotRepository chatbotRepository,
            ChatbotCustodianRepository chatbotCustodianRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianRepository = chatbotCustodianRepository;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    
    public List<UserDescriptor> getAll() {
        List<User> users = userRepository.findAll();
        List<UserDescriptor> usersReturn = new ArrayList<>();

        users.forEach( user -> {
            usersReturn.add( buildUserDescriptor(user) );
        });
        return usersReturn;
    }

    
    public UserDescriptor getById(String id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (!optionalUser.isPresent())
            return null;
        User user = optionalUser.get();
        return buildUserDescriptor(user);
    }

    
    public UserDescriptor getByUsername(String username) {
        Optional<User> optionalUser = userRepository.findByUserName(username);
        if (!optionalUser.isPresent())
            return null;
        User user = optionalUser.get();
        return buildUserDescriptor(user);
    }

    private UserDescriptor buildUserDescriptor(User user) {
        UserDescriptor userDescriptor = new UserDescriptor();
        userDescriptor.setId(user.getId());
        userDescriptor.setUserName(user.getUserName());
        userDescriptor.setFirstName(user.getFirstName());
        userDescriptor.setLastName(user.getLastName());
        userDescriptor.setEmail(user.getEmail());
        userDescriptor.setPhone(user.getPhone());
        userDescriptor.setComments(user.getComments());
        userDescriptor.setEnabled(user.isEnabled());
        userDescriptor.setRoles(user.getUserRoles().stream().map(r -> r.getRole().name()).collect(Collectors.toSet()));
        userDescriptor.setChatbotCustodianSet(user.getChatbotCustodianSet().stream().map(custodian -> custodian.getChatbot().getId()).collect(Collectors.toSet()));
        return userDescriptor;
    }


    
    public void saveFirstUserFromSignUp(UserDescriptor userDescriptor) throws ChatbotException{
        if (userRepository.findAll().stream().findAny().isPresent()) {
            throw new ChatbotException (ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_SIGNUP_UNAVAILABLE);
        }
        userDescriptor.getRoles().add(Role.ROLE_ADMIN.name());
        this.saveNewUser(userDescriptor);
    }


    
    public void saveNewUser(UserDescriptor userDescriptor) throws ChatbotException{
        if (userRepository.findByUserName(userDescriptor.getUserName()).isPresent()) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_ALREADY_EXISTS);
        }

        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUserName(userDescriptor.getUserName());
        enforceStrongPassword(userDescriptor.getUserPwd());
        user.setUserPass(passwordEncoder.encode(userDescriptor.getUserPwd()));
        user.setEnabled(true); //when a new users is created is always active

        user.setFirstName(userDescriptor.getFirstName());
        user.setLastName(userDescriptor.getLastName());
        user.setEmail(userDescriptor.getEmail());
        user.setPhone(userDescriptor.getPhone());
        user.setComments(userDescriptor.getComments());

        user.setUserRoles(userDescriptor.getRoles().stream().map(r -> {
            UserRole userRole = new UserRole();
            userRole.setId(UUID.randomUUID().toString());
            userRole.setRole(Role.valueOf(r));
            return userRole;
        }).collect(Collectors.toSet()));

        user.setCreateTs(Instant.now());
        userRepository.save(user);
    }

    public void enforceStrongPassword(String password) throws ChatbotException {
        int minLength = 8;
        String lowercasePattern = ".*[a-z].*";
        String uppercasePattern = ".*[A-Z].*";
        String digitPattern = ".*[0-9].*";
        String specialCharPattern = ".*[!@#$%^&*(),.?\":{}|<>].*";
        boolean isStrongPassword = true;

        if (password.length() < minLength) {
            isStrongPassword = false;
        }

        if (!Pattern.compile(lowercasePattern).matcher(password).matches()) {
            isStrongPassword = false;
        }

        if (!Pattern.compile(uppercasePattern).matcher(password).matches()) {
            isStrongPassword = false;
        }

        if (!Pattern.compile(digitPattern).matcher(password).matches()) {
            isStrongPassword = false;
        }

        if (!Pattern.compile(specialCharPattern).matcher(password).matches()) {
            isStrongPassword = false;
        }

        if (!isStrongPassword) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_PASSWORD_NOT_STRONG);
        }

    }

    
    public void changeUserPassword(String newPassword) throws ChatbotException{
        try {
            String username = getUsernameFromLoggedUser();
            User user = this.userRepository.findByUserName(username).get();
            enforceStrongPassword(newPassword);
            user.setUserPass(passwordEncoder.encode(newPassword));
            user.setUpdateTs(Instant.now());
            userRepository.save(user);
        } catch (ChatbotException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error("problem changing user password.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_ERROR_CHANGE_PASSWORD);
        }
    }

    
    public void changeUserPassword(String id, String newPassword) throws ChatbotException{
        try {
            User user = this.userRepository.findById(id).get();
            enforceStrongPassword(newPassword);
            user.setUserPass(passwordEncoder.encode(newPassword));
            user.setUpdateTs(Instant.now());
            userRepository.save(user);
        } catch (ChatbotException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error("problem changing user password.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_ERROR_CHANGE_PASSWORD);
        }
    }


    /***
     * Updates a user, but does not touch the password, neither username nor the custodianship set. to update password use method changeUserPassword
     * @param id
     * @param userDescriptor
     * @throws ChatbotException
     */
    
    public void updateUser(String id, UserDescriptor userDescriptor) throws ChatbotException{
        try {
            User user = this.userRepository.findById(id).get();
            String username = this.getUsernameFromLoggedUser();

            if (username.equals(user.getUserName())) {
                throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_YOU_CANT_CHANGE_OWN_USER);
            }

            // Set user roles
            List<UserRole> userRoles = this.userRoleRepository.findAllByUser(user);
            this.userRoleRepository.deleteAllInBatch(userRoles);
            user.setUserRoles(userDescriptor.getRoles().stream().map(r -> {
                UserRole userRole = new UserRole();
                userRole.setId(UUID.randomUUID().toString());
                userRole.setRole(Role.valueOf(r));
                return userRole;
            }).collect(Collectors.toSet()));
            user.setEnabled(userDescriptor.isEnabled());
            user.setFirstName(userDescriptor.getFirstName());
            user.setLastName(userDescriptor.getLastName());
            user.setEmail(userDescriptor.getEmail());
            user.setPhone(userDescriptor.getPhone());
            user.setComments(userDescriptor.getComments());
            user.setUpdateTs(Instant.now());
            userRepository.save(user);
        } catch (Exception ex) {
            logger.error("problem updating user.", ex);
            if (ex instanceof ChatbotException)
                throw ex;
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_ERROR_USER_NOT_FOUND);
        }
    }


    /***
     * updates a list of custodianship of chatbots for a user
     * @param id
     * @param custodianshipSet
     * @throws ChatbotException
     */
    
    public void updateUserCustodianshipSet(String id, Set<String> custodianshipSet) throws ChatbotException{
        try {
            User user = this.userRepository.findById(id).get();

            //Set chatbot custodians for the user
            List<ChatbotCustodian> chatbotCustodianList = this.chatbotCustodianRepository.findAllByUser(user);
            this.chatbotCustodianRepository.deleteAllInBatch(chatbotCustodianList);
            if (custodianshipSet != null && !custodianshipSet.isEmpty()) {
                user.setChatbotCustodianSet(custodianshipSet.stream().map(r -> {
                    ChatbotCustodian chatbotCustodian = new ChatbotCustodian();
                    chatbotCustodian.setId(UUID.randomUUID().toString());
                    Optional<Chatbot> optionalChatbot = chatbotRepository.findById(r);
                    if (optionalChatbot.isPresent()) {
                        Chatbot cb = optionalChatbot.get();
                        chatbotCustodian.setChatbot(cb);
                        chatbotCustodian.setUser(user);
                        return chatbotCustodian;
                    }
                    return null;
                }).collect(Collectors.toSet()));
            }

            user.setUpdateTs(Instant.now());
            userRepository.save(user);
        } catch (Exception ex) {
            logger.error("problem updating user custodianship set.", ex);
            if (ex instanceof ChatbotException)
                throw ex;
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_ERROR_USER_NOT_FOUND);
        }
    }

    /**
     * Retrieves the username of the currently logged-in user from the security context.
     *
     * @return the username of the logged-in user, or null if the username cannot be retrieved
     */
    public String getUsernameFromLoggedUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = ((org.springframework.security.core.userdetails.User) authentication.getPrincipal()).getUsername();
            return username;
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Checks if the currently logged-in user has an admin role.
     *
     * @return true if the logged-in user has a role of "ROLE_ADMIN", false otherwise
     */
    public boolean isLoggedUserAdmin() {
        String username = getUsernameFromLoggedUser();
        User user = getUserFromUsername(username);
        if (user == null)
            return false;

        return user.getUserRoles().stream().anyMatch(r -> r.getRole().equals(Role.ROLE_ADMIN));
    }

    /**
     * Retrieves a user based on the provided username.
     *
     * @param username the username of the user to be retrieved; must not be null, empty, or blank.
     * @return the {@code User} object if found and enabled; otherwise, returns {@code null}.
     */
    public User getUserFromUsername(final String username) {
        if (username == null)
            return null;
        if (username.trim().isEmpty() || username.trim().isBlank())
            return null;
        final User user = userRepository.findByUserName(username).orElse(null);
        if (user == null || !user.isEnabled())
            return null;
        return user;
    }


}