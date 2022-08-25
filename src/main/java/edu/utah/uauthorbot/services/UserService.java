package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Request;

import java.util.List;


public interface UserService {
    List<Request> getAll();
    void saveFirstUserFromSignUp(Request request) throws ChatbotException;
    void saveNewUser(Request request) throws ChatbotException;
    void changeUserPassword(String newPassword) throws ChatbotException;
    void changeUserPassword(Integer id, String newPassword) throws ChatbotException;
    void updateUser(Integer id, Request request) throws ChatbotException;
    Request getById(Integer id);
}