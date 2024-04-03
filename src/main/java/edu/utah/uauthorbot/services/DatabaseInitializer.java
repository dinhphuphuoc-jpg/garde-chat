package edu.utah.uauthorbot.services;


import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotCustodian;
import edu.utah.uauthorbot.model.entities.User;
import edu.utah.uauthorbot.model.entities.UserRole;
import edu.utah.uauthorbot.model.enums.Role;
import edu.utah.uauthorbot.repository.ChatbotCustodianRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ChatbotRepository chatbotRepository;
    private final ChatbotCustodianRepository chatbotCustodianRepository;
    private final Serialization serialization;
    private Logger logger = LoggerFactory.getLogger(this.getClass());


    public DatabaseInitializer(UserRepository userRepository, ChatbotRepository chatbotRepository, ChatbotCustodianRepository chatbotCustodianRepository, PasswordEncoder passwordEncoder, Serialization serialization) {
        this.userRepository = userRepository;
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianRepository = chatbotCustodianRepository;
        this.passwordEncoder = passwordEncoder;
        this.serialization = serialization;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {

        //we check is the user exist, if not we create a user based on the args.
        List<User> userList = userRepository.findAll();
        if (!userList.isEmpty()) {
            logger.info("Skipping database initialization. Database already initialized.");
            return;
        }

        logger.info("Initializing Database.");
        //create new user
        User adminUser = this.createNewAdminUser("admin", "admin");
        Chatbot chatbot = this.createChatbot("test", "testbot", null);
        this.addChatbotCustodian(chatbot, adminUser);
        userRepository.save(adminUser);
        logger.info("Database initialization complete.");
    }

    private User createNewAdminUser(String username, String password){
        User user = new User();
        user.setUserName(username);
        user.setUserPass(passwordEncoder.encode(password));
        user.setEnabled(true); //when a new users is created is always active
        Set<UserRole> userRoles = new HashSet<>();
        UserRole adminRole = new UserRole();
        adminRole.setUser(user);
        adminRole.setRole(Role.ROLE_ADMIN);
        UserRole nonAdminUserRole = new UserRole();
        nonAdminUserRole.setUser(user);
        nonAdminUserRole.setRole(Role.ROLE_USER);
        userRoles.add( adminRole );
        userRoles.add( nonAdminUserRole );
        user.setUserRoles(userRoles);
        userRepository.save(user);
        return user;
    }

    private Chatbot createChatbot(String title, String urlId, String openaiApiKey) {
        Chatbot chatbot = new Chatbot();
        chatbot.setTitle(title);
        chatbot.setUrlId(urlId);
        chatbot.setOpenAiApiKey(openaiApiKey);
        Properties properties = new Properties();
        properties.setCreateSessionSecret("Secret12345");
        properties.setDataSlots(new ArrayList<>());
        chatbot.setPropertiesJson( serialization.serializePojo(properties) );
        chatbotRepository.save(chatbot);
        return chatbot;
    }

    private ChatbotCustodian addChatbotCustodian(Chatbot chatbot, User user) {
        ChatbotCustodian chatbotCustodian = new ChatbotCustodian();
        chatbotCustodian.setChatbot(chatbot);
        chatbotCustodian.setUser(user);
        chatbotCustodianRepository.save(chatbotCustodian);
        return chatbotCustodian;
    }
}
