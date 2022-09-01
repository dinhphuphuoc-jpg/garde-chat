package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class ChatbotServiceImpl implements ChatbotService{
    @Autowired
    ChatbotRepository chatbotRepository;
    @Autowired
    RasaBuilder rasaBuilder;
    @Autowired
    Serialization serialization;
    @Autowired
    RestTemplate restTemplate;

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public Iterable<Chatbot> getChatbots() {
        Iterable<Chatbot> bots = chatbotRepository.findAll();

        bots.forEach( bot -> {
            if (bot.getPropertiesJson() != null && bot.getPropertiesJson().length() > 0 ) {
                bot.setProperties( serialization.deserializeProperties(bot.getPropertiesJson()) );
            }

            //when we get the list of bots, we don't send the content, hence setting the following properties to null
            bot.setContent(null);
            bot.setChatNodes(null);
            bot.setNodeTransitions(null);
        } );
        return bots;
    }

    @Override
    public Chatbot getChatbotById(Long id) {
        Optional<Chatbot> chatbotOptional = chatbotRepository.findById(id);
        if (chatbotOptional.isPresent()) {
            Chatbot bot = chatbotOptional.get();
            if (bot.getPropertiesJson() != null && bot.getPropertiesJson().length() > 0 ) {
                bot.setProperties( serialization.deserializeProperties(bot.getPropertiesJson()) );
            }
            return bot;
        }

        return null;
    }

    @Override
    public Long createChatbot(Chatbot bot) {
        bot.setPropertiesJson(serialization.serializeProperties(bot.getProperties()));
        chatbotRepository.save(bot);
        return bot.getId();
    }

    @Override
    public void updateChatbot (Chatbot bot) {
        bot.setPropertiesJson(serialization.serializeProperties(bot.getProperties()));
        if (bot.getId() == null) {
            return;
        }
        Optional<Chatbot> optionalChatbot = chatbotRepository.findById(bot.getId());
        if (!optionalChatbot.isPresent())
            return;

        Chatbot existingBot = optionalChatbot.get();
        existingBot.setTitle(bot.getTitle());
        existingBot.setContent(bot.getContent());

        chatbotRepository.save(bot);
//                rasaBuilder.buildRasaFiles(bot.getChatNodes(), bot.getNodeTransitions());

    }

    @Override
    public void trainBot(Long chatbotId, String botRasaModel) throws ChatbotException {
        try {
            Chatbot chatbot = this.getChatbotById(chatbotId);
            if (chatbot == null) return;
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
            //now we make a request to rasa to load the model
            this.loadTrainedModel(chatbot.getRasaServerUrl(), filename);
        } catch (Exception ex) {
            logger.error("Error during training/loading chatbot.", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_TRAINING_LOADING_ERROR);
        }
    }

    private void loadTrainedModel(String rasaServerUrl, String modelFilename) throws ChatbotException {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.ALL));

            Map<String, String> bodyMap = new HashMap<>();

            String fileLocation = "/Users/emersonborsato/rasa-bot/geninfa/models/";

            bodyMap.put("model_file", fileLocation + modelFilename);

            String targetUrl = rasaServerUrl + "/model";
            ResponseEntity<Object> responseEntityLoadModel = restTemplate.exchange(targetUrl, HttpMethod.PUT, new HttpEntity<>(bodyMap, headers), Object.class);
        } catch (Exception ex) {
            logger.error("Error during loading trained model. ", ex);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_TRAINING_LOADING_ERROR);
        }

    }
}
