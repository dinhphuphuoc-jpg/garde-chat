package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.NodeTransition;
import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
        chatbotDescriptor.setUrlId(chatbot.getUrlId());
        chatbotDescriptor.setOpenAiApiKey(chatbot.getOpenAiApiKey() ); //this is null so we don't disclose the API to the client
        chatbotDescriptor.setProperties( null );

        if (chatbot.getPropertiesJson() != null && chatbot.getPropertiesJson().length() > 0 ) {
            chatbotDescriptor.setProperties(serialization.deserializeFromJson(chatbot.getPropertiesJson(), Properties.class));
        }

        if (chatbot.getChatNodesJson() != null && chatbot.getChatNodesJson().length() > 0 ) {
            chatbotDescriptor.setChatNodes(serialization.deserializeListFromJson(chatbot.getChatNodesJson(), ChatNode.class));
        }
        if (chatbot.getNodeTransitionsJson() != null && chatbot.getNodeTransitionsJson().length() > 0 ) {
            chatbotDescriptor.setNodeTransitions(serialization.deserializeListFromJson(chatbot.getNodeTransitionsJson(), NodeTransition.class));
        }

        //sanity check: if we check if the node transitions have a sequence, if a sequence value 1 is assigned to the transition
        chatbotDescriptor.getNodeTransitions().forEach(nodeTransition -> {
            if (nodeTransition.getSequence() == null) nodeTransition.setSequence(1);
        });


        return  chatbotDescriptor;
    }

    @Override
    public Chatbot buildChatbot(ChatbotDescriptor chatbotDescriptor) {
        Chatbot chatbot = new Chatbot();

        chatbot.setId( chatbotDescriptor.getId() );
        chatbot.setTitle( chatbotDescriptor.getTitle() );
        chatbot.setContent( chatbotDescriptor.getContent() );
        chatbot.setUrlId(chatbotDescriptor.getUrlId());
        chatbot.setOpenAiApiKey(chatbotDescriptor.getOpenAiApiKey() ); //this is null so we don't disclose the API to the client

        chatbot.setPropertiesJson(serialization.serializePojo(chatbotDescriptor.getProperties()));

        chatbot.setChatNodesJson(serialization.serializePojo(chatbotDescriptor.getChatNodes()));
        chatbot.setNodeTransitionsJson(serialization.serializePojo(chatbotDescriptor.getNodeTransitions()));

        return chatbot;
    }
}
