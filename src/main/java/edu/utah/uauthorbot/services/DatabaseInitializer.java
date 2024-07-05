package edu.utah.uauthorbot.services;


import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utah.uauthorbot.model.DataInitializationParameters;
import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.TwilioAccount;
import edu.utah.uauthorbot.model.descriptors.ChatbotExportImportDescriptor;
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

import java.io.File;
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
    private final ChatbotService chatbotService;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    public DatabaseInitializer(UserRepository userRepository, ChatbotRepository chatbotRepository, ChatbotCustodianRepository chatbotCustodianRepository, PasswordEncoder passwordEncoder, Serialization serialization, ChatbotService chatbotService) {
        this.userRepository = userRepository;
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianRepository = chatbotCustodianRepository;
        this.passwordEncoder = passwordEncoder;
        this.serialization = serialization;
        this.chatbotService = chatbotService;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {

        DataInitializationParameters dataInitializationParameters = buildDataInitializationFromArguments(args);
        if (dataInitializationParameters == null) {
            logger.info("Skipping database initialization. Data Initialization parameters not provided nor correct. Parameters are title, urlid, username, password, openaiapikey, importfile, twiliophonenumber, twiliotoken, and twiliosid");
            return;
        }

        //we check is the user exist, if not we create a user based on the args.
        List<User> userList = userRepository.findAll();
        if (!userList.isEmpty()) {
            logger.info("Skipping database initialization. Database already initialized.");
            return;
        }

        logger.info("Initializing Database.");
        //create new user
        User adminUser = this.createNewAdminUser(dataInitializationParameters.getUsername(), dataInitializationParameters.getPassword());
        Chatbot chatbot = this.createChatbot(dataInitializationParameters.getTitle(), dataInitializationParameters.getUrlId(), dataInitializationParameters.getOpenAiApiKey(), dataInitializationParameters.getTwilioPhoneNumber(), dataInitializationParameters.getTwilioToken(), dataInitializationParameters.getTwilioSID());
        this.addChatbotCustodian(chatbot, adminUser);
        userRepository.save(adminUser);
        chatbotService.importChatbot(chatbot.getId(), dataInitializationParameters.getImportDescriptor(), false);
        logger.info("Database initialization complete.");
    }

    /**
     * Builds the data initialization parameters from the command line arguments.
     *
     * @param args The command line arguments.
     * @return The initialized DataInitializationParameters object, or null if the required arguments are not present.
     */
    private DataInitializationParameters buildDataInitializationFromArguments(String... args) {
        DataInitializationParameters initializationParameters = new DataInitializationParameters();
        if (args == null) {
            return null;
        }

        boolean allMininumRequiredParamsPresent, urlIdPresent, titlePresent, usernamePresent, passwordPresent, openaiApiKeyPresent, importFilePresent, twilioTokenPresent, twilioSIDPresent, twilioPhoneNumberPresent;
        urlIdPresent=titlePresent=usernamePresent=passwordPresent=openaiApiKeyPresent=importFilePresent=twilioTokenPresent=twilioSIDPresent=twilioPhoneNumberPresent = false;

        for (String arg : args) {
            String[] keyValue = arg.split("=");
            if (keyValue.length != 2) {
                logger.info("Invalid initialization parameter: " + arg);
                continue;
            }
            String key = keyValue[0].toLowerCase();
            String value = keyValue[1];
            switch (key) {
                case "urlid":
                    urlIdPresent = true;
                    initializationParameters.setUrlId(value);
                    break;
                case "title":
                    initializationParameters.setTitle(value);
                    titlePresent = true;
                initializationParameters.setTitle(value);
                    break;
                case "username":
                    initializationParameters.setUsername(value);
                    usernamePresent = true;
                    break;
                case "password":
                    initializationParameters.setPassword(value);
                    passwordPresent = true;
                    break;
                case "openaiapikey":
                    initializationParameters.setOpenAiApiKey(value);
                    openaiApiKeyPresent = true;
                    break;
                case "importfile":
                    ChatbotExportImportDescriptor importDescriptor = buildChatbotExportImportDescriptor(value);
                    if (importDescriptor != null) {
                        importFilePresent = true;
                        initializationParameters.setImportDescriptor(importDescriptor);
                    }
                    break;
                case "twiliosid":
                    initializationParameters.setTwilioSID(value);
                    twilioSIDPresent = true;
                    break;
                case "twiliophonenumber":
                    initializationParameters.setTwilioPhoneNumber(value);
                    twilioPhoneNumberPresent = true;
                    break;
                case "twiliotoken":
                    initializationParameters.setTwilioToken(value);
                    twilioTokenPresent = true;
                    break;
                default:
                    logger.info("Unrecognized initialization parameter: " + arg);
                    break;
            }
        }

        //if one twilio is present, all twilio params must be present.
        boolean twilioParamsOk = twilioTokenPresent || twilioSIDPresent || twilioPhoneNumberPresent ? twilioTokenPresent && twilioSIDPresent && twilioPhoneNumberPresent : true;

        allMininumRequiredParamsPresent = urlIdPresent && titlePresent && usernamePresent && passwordPresent && openaiApiKeyPresent && importFilePresent && twilioParamsOk;
        if (!allMininumRequiredParamsPresent) return null;
        return initializationParameters;
    }

    /**
     * Builds a ChatbotExportImportDescriptor object by deserializing the given value from JSON.
     *
     * @param value The JSON string to be deserialized.
     * @return The deserialized ChatbotExportImportDescriptor object,
     *         or null if an error occurred during deserialization.
     */
    private ChatbotExportImportDescriptor buildChatbotExportImportDescriptor(String value) {
        try {
            File jsonFile = new File(value);
            ObjectMapper mapper = new ObjectMapper();
            ChatbotExportImportDescriptor chatbotExportImportDescriptor = mapper.readValue(jsonFile, ChatbotExportImportDescriptor.class);
            logger.info("Deserialized Import File successfully.");
            return chatbotExportImportDescriptor;
        } catch (Exception ex) {
            logger.error("Error at deserializing the import file.", ex);
            return null;
        }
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

    private Chatbot createChatbot(String title, String urlId, String openaiApiKey, String twilioPhoneNumber, String twilioToken, String twilioSID) {
        Chatbot chatbot = new Chatbot();
        chatbot.setTitle(title);
        chatbot.setUrlId(urlId);;
        chatbot.setOpenAiApiKey(openaiApiKey);
        chatbot.setNodeTransitions(new ArrayList<>());
        chatbot.setChatNodes(new ArrayList<>());
        Properties properties = new Properties();
        properties.setCreateSessionSecret("");
        properties.setDataSlots(new ArrayList<>());
        chatbot.setProperties( properties);

        TwilioAccount twilioAccount = new TwilioAccount();
        twilioAccount.setAccountSid(twilioSID);
        twilioAccount.setPhoneNumber(twilioPhoneNumber);
        twilioAccount.setAuthToken(twilioToken);
        chatbot.setTwilioAccount(twilioAccount);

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
