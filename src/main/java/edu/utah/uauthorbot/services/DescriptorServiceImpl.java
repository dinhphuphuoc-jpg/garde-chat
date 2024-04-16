package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.NodeTransition;
import edu.utah.uauthorbot.model.Properties;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DescriptorServiceImpl implements DescriptorService{
    @Autowired
    Serialization serialization;
    @Autowired
    ChatbotRepository chatbotRepository;

    @Override
    public ChatbotDescriptor buildChatbotDescriptor(Chatbot chatbot) {
        if (chatbot == null)
            return  null;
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

    @Override
    public OpenAiAssistantDescriptor buildOpenAiAssistantDescriptor(OpenAiAssistant openAiAssistant) {
        OpenAiAssistantDescriptor descriptor = new OpenAiAssistantDescriptor();

        descriptor.setId( openAiAssistant.getId() );
        descriptor.setChatbotId(openAiAssistant.getChatbot().getId());
        descriptor.setOpenaiId(openAiAssistant.getOpenaiId());
        descriptor.setOpenaiName(openAiAssistant.getOpenaiName());
        descriptor.setOpenaiModel(openAiAssistant.getOpenaiModel());
        descriptor.setOpenaiDescription(openAiAssistant.getOpenaiDescription());
        descriptor.setOpenaiObject(openAiAssistant.getOpenaiObject());
        descriptor.setOpenaiCreatedAt(openAiAssistant.getOpenaiCreatedAt());
        descriptor.setOpenaiInstructions(openAiAssistant.getOpenaiInstructions());
        descriptor.setOpenaiTools(openAiAssistant.getOpenaiTools());
        descriptor.setOpenaiFileIds(openAiAssistant.getOpenaiFileIds());
        descriptor.setOpenaiMetadata(openAiAssistant.getOpenaiMetadata());
        return descriptor;
    }

    @Override
    public OpenAiAssistant buildOpenAiAssistant(OpenAiAssistantDescriptor descriptor) {
        OpenAiAssistant openAiAssistant = new OpenAiAssistant();
        openAiAssistant.setId(descriptor.getId() );
        openAiAssistant.setChatbot( chatbotRepository.findById(descriptor.getChatbotId()).get() );
        openAiAssistant.setOpenaiId(descriptor.getOpenaiId());
        openAiAssistant.setOpenaiName(descriptor.getOpenaiName());
        openAiAssistant.setOpenaiModel(descriptor.getOpenaiModel());
        openAiAssistant.setOpenaiDescription(descriptor.getOpenaiDescription());
        openAiAssistant.setOpenaiObject(descriptor.getOpenaiObject());
        openAiAssistant.setOpenaiCreatedAt(descriptor.getOpenaiCreatedAt());
        openAiAssistant.setOpenaiInstructions(descriptor.getOpenaiInstructions());
        openAiAssistant.setOpenaiTools(descriptor.getOpenaiTools());
        openAiAssistant.setOpenaiFileIds(descriptor.getOpenaiFileIds());
        openAiAssistant.setOpenaiMetadata(descriptor.getOpenaiMetadata());
        return openAiAssistant;
    }
}
