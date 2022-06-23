package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.Chatbot;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ChatbotServiceImpl implements ChatbotService{
    @Autowired
    ChatbotRepository chatbotRepository;
    @Autowired
    RasaBuilder rasaBuilder;
    @Autowired
    Serialization serialization;


    @Override
    public Iterable<Chatbot> getChatbots() {
        Iterable<Chatbot> bots = chatbotRepository.findAll();

        bots.forEach( bot -> {
            if (bot.getPropertiesJson() != null && bot.getPropertiesJson().length() > 0 ) {
                bot.setProperties( serialization.deserializeProperties(bot.getPropertiesJson()) );
            }
        } );
        return bots;
    }

    @Override
    public Chatbot getChatbotById(Long id) {
        Optional<Chatbot> chatbotOptional = chatbotRepository.findById(id);
        if (chatbotOptional.isPresent())
            return chatbotOptional.get();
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





}
