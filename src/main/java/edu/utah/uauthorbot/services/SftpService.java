package edu.utah.uauthorbot.services;

public interface SftpService {
    void addToSftpQueue(String chatbotSessionId);
    void deleteSftp(String chatbotSessionId);
    void executeSftpCall(String chatbotSessionId);
}
