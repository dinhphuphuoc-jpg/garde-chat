package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;

import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotTrainedModel;
import edu.utah.uauthorbot.model.entities.User;
import edu.utah.uauthorbot.model.enums.Role;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.ChatbotTrainedModelRepository;
import edu.utah.uauthorbot.repository.UserRepository;
import edu.utah.uauthorbot.util.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class ChatbotServiceImpl implements ChatbotService{
    @Autowired
    ChatbotRepository chatbotRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    ChatbotTrainedModelRepository chatbotTrainedModelRepository;
    @Autowired
    Serialization serialization;
    @Autowired
    RestTemplate restTemplate;
    @Autowired
    UserService userService;
    @Autowired
    ChatbotCustodianService chatbotCustodianService;
    @Autowired
    DescriptorService descriptorService;
    @Autowired
    JdbcTemplate jdbcTemplate;


    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public List<ChatbotDescriptor> getChatbots() {
        User user = userService.getUserFromUsername(userService.getUsernameFromLoggedUser());
        if (user == null)
            return null;
        Iterable<Chatbot> bots = chatbotRepository.findAll();
        List<ChatbotDescriptor> chatbotDescriptors = new ArrayList<>();

        //if user is not admin, filter out bots where user is not custodian
        if (!isUserAdmin(user)) {
            Iterator<Chatbot> chatbotIterator = bots.iterator();
            while (chatbotIterator.hasNext()) {
                Chatbot cb = chatbotIterator.next();
                if (!chatbotCustodianService.isUserCustodianOfChatbot(user, descriptorService.buildChatbotDescriptor(cb)))
                    chatbotIterator.remove();
            }
        }

        bots.forEach( bot -> {
            ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( bot );

            //when we get the list of bots, we don't send the content, hence setting the following properties to null
            chatbotDescriptor.setContent(null);
            chatbotDescriptor.setOpenAiApiKey(null);
            chatbotDescriptor.setChatNodes(null);
            chatbotDescriptor.setNodeTransitions(null);
            chatbotDescriptors.add(chatbotDescriptor);
        } );


        return chatbotDescriptors;
    }


    private boolean isUserAdmin(User user) {
        return user.getUserRoles().stream().filter(userRole -> userRole.getRole() == Role.ROLE_ADMIN).findAny().isPresent();
    }
    @Override
    public ChatbotDescriptor getChatbotById(Long id) {
        if (id == null)
            return null;
        return this.getChatbotFromOptional( chatbotRepository.findById(id) );
    }

    @Override
    public Long getChatbotIdByUrlId(String urlId) {
        try {
            Long chatbotId = jdbcTemplate.queryForObject("select id from chatbot where url_id = ? ", Long.class, urlId);
            return chatbotId;
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    private ChatbotDescriptor getChatbotFromOptional(Optional<Chatbot> optionalChatbot) {
        if (optionalChatbot.isPresent()) {
            ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(optionalChatbot.get());
            return chatbotDescriptor;
        }
        return null;
    }

    //a chatbot can only be created if the user is a admin
    @Override
    public Long createChatbot(ChatbotDescriptor bot) throws ChatbotException {
        User user = userService.getUserFromUsername(userService.getUsernameFromLoggedUser());
        if (!isUserAdmin(user)) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_CREATE_CHATBOT);
        }

        Chatbot chatbot = descriptorService.buildChatbot(bot);

        chatbotRepository.save(chatbot);
        return chatbot.getId();
    }

    //a bot can only be updated if the user is listed as the custodian of the bot
    @Override
    public void updateChatbot (ChatbotDescriptor chatbotDescriptor) throws ChatbotException {
        Chatbot bot = descriptorService.buildChatbot(chatbotDescriptor);
//        bot.setPropertiesJson(serialization.serializeProperties(c.getProperties()));
        if (bot.getId() == null) {
            return;
        }
        Optional<Chatbot> optionalChatbot = chatbotRepository.findById(bot.getId());
        if (!optionalChatbot.isPresent())
            return;

        Chatbot existingBot = optionalChatbot.get();
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot( descriptorService.buildChatbotDescriptor(existingBot));


        existingBot.setTitle(bot.getTitle());

        //this prevents to erase the bot content if empty content is passed.
        if (bot.getContent() == null || bot.getContent().trim().isEmpty() || bot.getContent().trim().isBlank()) {
            bot.setContent(existingBot.getContent());
        }

        //this prevents to erase the bot content if empty content is passed.
        if (bot.getOpenAiApiKey() == null || bot.getOpenAiApiKey().trim().isEmpty() || bot.getOpenAiApiKey().trim().isBlank()) {
            bot.setOpenAiApiKey(existingBot.getOpenAiApiKey());
        }

        chatbotRepository.save(bot);

    }

    @Override
    public void trainBot(Long chatbotId, String botRasaModel) throws ChatbotException {
        try {
            Chatbot chatbot = descriptorService.buildChatbot(  this.getChatbotById(chatbotId) );
            if (chatbot == null) return;

            this.chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(descriptorService.buildChatbotDescriptor(chatbot));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.set("Content-Type", "application/x-yml; charset=utf-8");
            headers.setAccept(Collections.singletonList(MediaType.ALL));
            headers.add("Accept-Encoding", "gzip, deflate, br");
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_OCTET_STREAM));
            String rasaUrl = chatbot.getRasaServerUrl() + "/model/train?save_to_default_model_directory=true&force_training=false&augmentation=50&num_threads=1";

            ResponseEntity<byte[]> responseEntityTrain = restTemplate.exchange(rasaUrl, HttpMethod.POST, new HttpEntity<>(botRasaModel, headers), new ParameterizedTypeReference<byte[]>() {
            });
            String filename = responseEntityTrain.getHeaders().get("filename").get(0);
            //now we save the trained model in the table, so rasa can pick it up
            byte[] trainedContent = responseEntityTrain.getBody();
            this.saveTrainedModel(chatbot, filename, trainedContent);
        } catch (Exception ex) {
            logger.error("Error during training/loading chatbot.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_TRAINING_LOADING_ERROR);
        }
    }

    private void saveTrainedModel(Chatbot chatbot, String filename, byte[] trainedModelContent) {
        //assembling the object
        ChatbotTrainedModel chatbotTrainedModel = new ChatbotTrainedModel();
        chatbotTrainedModel.setId(UUID.randomUUID().toString());
        chatbotTrainedModel.setCurrent(true);
        chatbotTrainedModel.setChatbot(chatbot);
        chatbotTrainedModel.setFileName(filename);
        chatbotTrainedModel.setTrainedContentModel(trainedModelContent);
        chatbotTrainedModel.setContent(chatbot.getContent());
        chatbotTrainedModel.setPropertiesJson(chatbot.getPropertiesJson());
        chatbotTrainedModel.setTrainedTs(Utils.now());
        chatbotTrainedModel.setTrainedContentHash( Integer.toString(trainedModelContent.hashCode()) );

        //set all previous chatbot trained models current flag to false (if any)
        jdbcTemplate.update("update chatbot_trained_model set is_current = ? where chatbot_id = ?", false, chatbot.getId());

        //delete the previous models so we save space on the database
        //jdbcTemplate.update("delete from chatbot_trained_model where chatbot_id = ?", chatbot.getId());

        //save the current chatbot trained model in the database
        chatbotTrainedModelRepository.save(chatbotTrainedModel);
    }
}
