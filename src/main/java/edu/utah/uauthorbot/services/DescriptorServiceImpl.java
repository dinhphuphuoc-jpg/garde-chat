package edu.utah.uauthorbot.services;

import com.google.gson.reflect.TypeToken;
import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;

@Service
public class DescriptorServiceImpl implements DescriptorService{
    @Autowired
    Serialization serialization;

    @Override
    public ChatbotDescriptor buildChatbotDescriptor(Chatbot chatbot) {
        ChatbotDescriptor chatbotDescriptor = new ChatbotDescriptor();
        chatbotDescriptor.setId( chatbot.getId() );
        chatbotDescriptor.setTitle( chatbot.getTitle() );
        chatbotDescriptor.setContent( chatbot.getContent() );
        chatbotDescriptor.setRasaServerUrl( chatbot.getRasaServerUrl() );
        chatbotDescriptor.setUrlId(chatbot.getUrlId());
        chatbotDescriptor.setOpenAiApiKey(chatbot.getOpenAiApiKey() ); //this is null so we don't disclose the API to the client
        chatbotDescriptor.setProperties( null );

        if (chatbot.getPropertiesJson() != null && chatbot.getPropertiesJson().length() > 0 ) {
            chatbotDescriptor.setProperties(serialization.deserializeFromJson(chatbot.getPropertiesJson(), Properties.class));
        }

        if (chatbot.getChatNodesJson() != null && chatbot.getChatNodesJson().length() > 0 ) {
            chatbotDescriptor.setChatNodes(serialization.deserializeFromJson(chatbot.getChatNodesJson(), chatbotDescriptor.getChatNodes().getClass()));
        }
        if (chatbot.getNodeTransitionsJson() != null && chatbot.getNodeTransitionsJson().length() > 0 ) {
            chatbotDescriptor.setNodeTransitions(serialization.deserializeFromJson(chatbot.getNodeTransitionsJson(), chatbotDescriptor.getNodeTransitions().getClass()));
        }


        return  chatbotDescriptor;
    }

    @Override
    public Chatbot buildChatbot(ChatbotDescriptor chatbotDescriptor) {
        Chatbot chatbot = new Chatbot();

        chatbot.setId( chatbotDescriptor.getId() );
        chatbot.setTitle( chatbotDescriptor.getTitle() );
        chatbot.setContent( chatbotDescriptor.getContent() );
        chatbot.setRasaServerUrl( chatbotDescriptor.getRasaServerUrl() );
        chatbot.setUrlId(chatbotDescriptor.getUrlId());
        chatbot.setOpenAiApiKey(chatbotDescriptor.getOpenAiApiKey() ); //this is null so we don't disclose the API to the client

        chatbot.setPropertiesJson(serialization.serializePojo(chatbotDescriptor.getProperties()));

        chatbot.setChatNodesJson(serialization.serializePojo(chatbotDescriptor.getChatNodes()));
        chatbot.setNodeTransitionsJson(serialization.serializePojo(chatbotDescriptor.getNodeTransitions()));

        return chatbot;
    }
}
