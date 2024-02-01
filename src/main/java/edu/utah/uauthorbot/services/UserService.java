package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.descriptors.UserDescriptor;
import edu.utah.uauthorbot.model.entities.User;

import java.util.List;
import java.util.Set;


public interface UserService {
    List<UserDescriptor> getAll();
    void saveFirstUserFromSignUp(UserDescriptor userDescriptor) throws ChatbotException;
    void saveNewUser(UserDescriptor userDescriptor) throws ChatbotException;
    void changeUserPassword(String newPassword) throws ChatbotException;
    void changeUserPassword(Integer id, String newPassword) throws ChatbotException;
    void updateUser(Integer id, UserDescriptor userDescriptor) throws ChatbotException;
    void updateUserCustodianshipSet(Integer id, Set<Long> custodianshipSet) throws ChatbotException;
    UserDescriptor getById(Integer id);
    UserDescriptor getByUsername(String username);
    String getUsernameFromLoggedUser();
    User getUserFromUsername(String username);
}