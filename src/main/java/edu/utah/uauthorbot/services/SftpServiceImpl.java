package edu.utah.uauthorbot.services;

import com.jcraft.jsch.*;
import edu.utah.uauthorbot.model.SftpTarget;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.entities.SftpCall;
import edu.utah.uauthorbot.model.enums.CallStatus;
import edu.utah.uauthorbot.repository.SftpCallRepository;
import edu.utah.uauthorbot.util.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SftpServiceImpl implements SftpService {
    private final ChatbotSessionService chatbotSessionService;
    private final SftpCallRepository sftpCallRepository;
    private final ThreadPoolTaskExecutor taskExecutor;
    private final Serialization serialization;
    private final DescriptorService descriptorService;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${sftpCallMaxAttempts}")
    private int sftpCallMaxAttempts;

    public SftpServiceImpl (
            ChatbotSessionService chatbotSessionService,
            SftpCallRepository sftpCallRepository,
            ThreadPoolTaskExecutor taskExecutor,
            Serialization serialization,
            DescriptorService descriptorService){
        this.chatbotSessionService = chatbotSessionService;
        this.sftpCallRepository = sftpCallRepository;
                this.taskExecutor = taskExecutor;
                this.serialization = serialization;
                this.descriptorService = descriptorService;

    }


    @Override
    public void deleteSftp(String chatbotSessionId) {
        SftpCall sftpCall = sftpCallRepository.findSftpCallByChatbotSessionId(chatbotSessionId);
        if (sftpCall == null)
            return;
        sftpCallRepository.deleteById(sftpCall.getId());
    }

    @Override
    public void addToSftpQueue(String chatbotSessionId) {
        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);
        //only add to the queue sessions that have a callback URL.
        ChatbotDescriptor chatbotDescriptor =  descriptorService.buildChatbotDescriptor(chatbotSession.getChatbot());

        if (!chatbotSession.isPersistViaSftpWhenClosed() || chatbotDescriptor.getProperties().getSftpTarget() == null)
            return;

        SftpCall sftpCall = new SftpCall();

        sftpCall.setId( UUID.randomUUID().toString() );
        sftpCall.setChatbotSession(chatbotSession);
        sftpCall.setAttempts( 0 );
        sftpCall.setCreateTs( Utils.now() );
        sftpCall.setStatus( CallStatus.NEW );
        sftpCallRepository.save(sftpCall);
    }


    @Scheduled(cron = "${sftpExecutionScheduleCron}")
    private void scheduleRunSftps() {
        List<SftpCall> newSftpCalls =  sftpCallRepository.findAllByStatus(CallStatus.NEW);
        List<SftpCall> failedSftpCalls =  sftpCallRepository.findAllByStatusAndAttemptsIsLessThanEqual(CallStatus.ERROR, sftpCallMaxAttempts);

        List<SftpCall> allSftpCalls = new ArrayList<>();
        allSftpCalls.addAll(newSftpCalls );
        allSftpCalls.addAll(failedSftpCalls);

        for (int i = 0; i< allSftpCalls.size(); i++) {
            SftpCall sftpCall = allSftpCalls.get(i);
            taskExecutor.execute(taskSftpCall(sftpCall.getChatbotSession().getId()));
        };
        logger.info("Sftp scheduled method Executed");
    }

    private Runnable taskSftpCall(String chatbotSessionId) {
        return () -> {
            this.executeSftpCall(chatbotSessionId);
        };
    }

    @Override
    public void executeSftpCall(String chatbotSessionId) {
        logger.info("Executing sftp id: " + chatbotSessionId);

        ChatbotSession chatbotSession = chatbotSessionService.getById(chatbotSessionId);
        if (chatbotSession == null) {
            logger.error("Chatbot sessionId ("+chatbotSessionId+") not found for sftp call execution");
            return;
        }

        ChatbotDescriptor chatbot = descriptorService.buildChatbotDescriptor( chatbotSession.getChatbot() );

        if (chatbot.getProperties().getSftpTarget() == null || !chatbotSession.isPersistViaSftpWhenClosed()) {
            logger.error("No SFTP target available for session ("+chatbotSessionId+")");
            return;
        }


        Exception responseException = null;
        try {
            ChatbotSessionDescriptor chatbotSessionDescriptor = this.chatbotSessionService.buildChatbotSessionDescriptor(chatbotSession);
            String sessionDescriptorString = this.serialization.serializePojo(chatbotSessionDescriptor);
            InputStream sessionDescriptorInputStream = new ByteArrayInputStream(sessionDescriptorString.getBytes());


            ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbotSession.getChatbot());
            SftpTarget sftpTarget = chatbotDescriptor.getProperties().getSftpTarget();
            ChannelSftp channelSftp = setupJsch(sftpTarget);
            channelSftp.connect();

//            String localFile = "src/main/resources/sample.txt";
//            String remoteDir = "remote_sftp_test/";

            String adjustedDirectoryName = adjustDirectoryName(sftpTarget.getDirectory());

            String filename = "chatbotId_" + chatbot.getId() + "__sessionId_" + chatbotSessionId + ".json";

            channelSftp.put(sessionDescriptorInputStream, adjustedDirectoryName + filename);

            channelSftp.exit();
        } catch (JSchException | SftpException ex) {
            logger.error("Error when executing sftp call for chatbot session ("+chatbotSessionId+")", ex);
            responseException = ex;
//            return;
        }

        SftpCall sftpCall = sftpCallRepository.findSftpCallByChatbotSessionId(chatbotSessionId);

        sftpCall.setAttempts( sftpCall.getAttempts() + 1 );
        sftpCall.setLastAttemptTs( Utils.now() );

        if (responseException != null) {
            sftpCall.setStatus(CallStatus.ERROR);
            sftpCall.setLastAttemptErrorMsg(responseException.getMessage());
        } else {
            sftpCall.setStatus(CallStatus.SUCCESS);
        }
        sftpCallRepository.save(sftpCall);
    }


    /**
     * This function checks if there's a leaning slash on the directory and removes it.
     * it also checks if there's a trailing slash, and if not add one.
     * @param directory
     * @return
     */
    private String adjustDirectoryName (String directory) {
        while (directory.startsWith("/") || directory.startsWith("\\") ) {
            directory = directory.substring(1);
        }

        while (directory.endsWith("/") || directory.endsWith("\\") ) {
            directory = directory.substring(0, directory.length() - 1);
        }
        directory += "/";
        return directory;
    }


    private ChannelSftp setupJsch(SftpTarget sftpTarget) throws JSchException {
        JSch jsch = new JSch();
        //jsch.setKnownHosts("/Users/emersonborsato/.ssh/known_hosts");
        Session jschSession = jsch.getSession( sftpTarget.getUsername(), sftpTarget.getHost());
        jschSession.setConfig("StrictHostKeyChecking", "no");
        jschSession.setPassword(sftpTarget.getPassword());
        jschSession.connect();
        return (ChannelSftp) jschSession.openChannel("sftp");
    }

}
