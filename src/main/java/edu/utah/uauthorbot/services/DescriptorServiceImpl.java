package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.NodeTransition;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.OpenAiAssistant;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DescriptorServiceImpl implements DescriptorService{
    private final ChatbotRepository chatbotRepository;

    public DescriptorServiceImpl(ChatbotRepository chatbotRepository) {
        this.chatbotRepository = chatbotRepository;
    }

    @Override
    public ChatbotDescriptor buildChatbotDescriptor(Chatbot chatbot) {
        if (chatbot == null)
            return  null;
        ChatbotDescriptor chatbotDescriptor = new ChatbotDescriptor();
        chatbotDescriptor.setId( chatbot.getId() );
        chatbotDescriptor.setTitle( chatbot.getTitle() );
        chatbotDescriptor.setContent( chatbot.getContent() );
        chatbotDescriptor.setUrlId(chatbot.getUrlId());
        chatbotDescriptor.setOpenAiApiKey(chatbot.getOpenAiApiKey() );
        chatbotDescriptor.setProperties( chatbot.getProperties() );
        chatbotDescriptor.setChatNodes( chatbot.getChatNodes() );
        chatbotDescriptor.setProperties( chatbot.getProperties() );
        chatbotDescriptor.setTwilioAccount(chatbot.getTwilioAccount());
        chatbotDescriptor.setRedcapAccount(chatbot.getRedcapAccount());

        //sanity check: if we check if the node transitions have a sequence, if not a sequence value 1 is assigned to the transition
        List<NodeTransition> nodeTransitions = chatbot.getNodeTransitions();
        if (nodeTransitions != null) {
            nodeTransitions.forEach(nodeTransition -> {
                if (nodeTransition.getSequence() == null) nodeTransition.setSequence(1);
            });
            chatbotDescriptor.setNodeTransitions(nodeTransitions);
        }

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

        chatbot.setProperties(chatbotDescriptor.getProperties());

        chatbot.setChatNodes(chatbotDescriptor.getChatNodes());
        chatbot.setNodeTransitions(chatbotDescriptor.getNodeTransitions());
        chatbot.setTwilioAccount(chatbotDescriptor.getTwilioAccount());
        chatbot.setRedcapAccount(chatbotDescriptor.getRedcapAccount());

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
        descriptor.setKnowledgeReferenceIds(openAiAssistant.getKnowledgeReferenceIds());
        descriptor.setOpenaiMetadata(openAiAssistant.getOpenaiMetadata());
        return descriptor;
    }

    @Override
    public OpenAiAssistant buildOpenAiAssistant(OpenAiAssistantDescriptor descriptor) {
        OpenAiAssistant openAiAssistant = new OpenAiAssistant();
        openAiAssistant.setId(descriptor.getId() );
        openAiAssistant.setChatbot( chatbotRepository.findById(descriptor.getChatbotId()).get() );
        openAiAssistant.setOpenaiId(descriptor.getOpenaiId());
        openAiAssistant.setKnowledgeReferenceIds(descriptor.getKnowledgeReferenceIds());
        openAiAssistant.setOpenaiName(descriptor.getOpenaiName());
        openAiAssistant.setOpenaiModel(descriptor.getOpenaiModel());
        openAiAssistant.setOpenaiDescription(descriptor.getOpenaiDescription());
        openAiAssistant.setOpenaiObject(descriptor.getOpenaiObject());
        openAiAssistant.setOpenaiCreatedAt(descriptor.getOpenaiCreatedAt());
        openAiAssistant.setOpenaiInstructions(descriptor.getOpenaiInstructions());
        openAiAssistant.setOpenaiTools(descriptor.getOpenaiTools());
        openAiAssistant.setOpenaiMetadata(descriptor.getOpenaiMetadata());
        return openAiAssistant;
    }
}
