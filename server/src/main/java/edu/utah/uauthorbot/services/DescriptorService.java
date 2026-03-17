package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.NodeTransition;
import edu.utah.uauthorbot.model.descriptors.AiAssistantDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotSessionDescriptor;
import edu.utah.uauthorbot.model.entities.AiAssistant;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DescriptorService {
    private final ChatbotRepository chatbotRepository;

    public DescriptorService(ChatbotRepository chatbotRepository) {
        this.chatbotRepository = chatbotRepository;
    }

    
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
        chatbotDescriptor.setDescription( chatbot.getDescription());

        return  chatbotDescriptor;
    }

    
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
        chatbot.setDescription(chatbotDescriptor.getDescription());

        return chatbot;
    }

    
    public AiAssistantDescriptor buildOpenAiAssistantDescriptor(AiAssistant aiAssistant) {
        AiAssistantDescriptor descriptor = new AiAssistantDescriptor();

        descriptor.setId( aiAssistant.getId() );
        descriptor.setChatbotId(aiAssistant.getChatbot().getId());
        descriptor.setName(aiAssistant.getName());
        descriptor.setLlmModel(aiAssistant.getLlmModel());
        descriptor.setDescription(aiAssistant.getDescription());
        descriptor.setInstructions(aiAssistant.getInstructions());
        descriptor.setKnowledgeReferenceIds(aiAssistant.getKnowledgeReferenceIds());
        descriptor.setParameters(aiAssistant.getParameters());
        descriptor.setEnabled(aiAssistant.isEnabled());
        return descriptor;
    }

    
    public AiAssistant buildAiAssistant(AiAssistantDescriptor descriptor) {
        AiAssistant aiAssistant = new AiAssistant();
        aiAssistant.setId(descriptor.getId() );
        aiAssistant.setChatbot( chatbotRepository.findById(descriptor.getChatbotId()).get() );
        aiAssistant.setKnowledgeReferenceIds(descriptor.getKnowledgeReferenceIds());
        aiAssistant.setName(descriptor.getName());
        aiAssistant.setLlmModel(descriptor.getLlmModel());
        aiAssistant.setDescription(descriptor.getDescription());
        aiAssistant.setInstructions(descriptor.getInstructions());
        aiAssistant.setParameters(descriptor.getParameters());
        aiAssistant.setEnabled(descriptor.isEnabled());
        return aiAssistant;
    }

    /**
     * Constructs a {@link ChatbotSessionDescriptor} object from a given {@link ChatbotSession}.
     *
     * @param chatbotSession the chatbot session entity to convert into a descriptor
     * @return a descriptor object that contains the details of the provided chatbot session
     */
    public ChatbotSessionDescriptor buildChatbotSessionDescriptor(ChatbotSession chatbotSession) {
        ChatbotSessionDescriptor chatbotSessionDescriptor = new ChatbotSessionDescriptor();
        chatbotSessionDescriptor.setSessionId( chatbotSession.getId() );
        chatbotSessionDescriptor.setLabel(chatbotSession.getLabel() );
        chatbotSessionDescriptor.setTranscript( chatbotSession.getTranscript() );
        chatbotSessionDescriptor.setProfile(chatbotSession.getProfile());
        String status;
        switch (chatbotSession.getStatus()) {
            case IN_PROGRESS:
                status = "IN_PROGRESS";
                break;
            case CLOSED:
                status = "CLOSED";
                break;
            case CREATED:
                status = "CREATED";
                break;
            default:
                status = "";
                break;
        }

        chatbotSessionDescriptor.setStatus( status );
        chatbotSessionDescriptor.setCreateTsMillis( chatbotSession.getCreateTs().toInstant().toEpochMilli() );
        if (chatbotSession.getFinishTs() != null)
            chatbotSessionDescriptor.setFinishTsMillis( chatbotSession.getFinishTs().toInstant().toEpochMilli() );
        chatbotSessionDescriptor.setData( chatbotSession.getDataSlots());

        String statusReason = "";
        if (chatbotSession.getStatusReason() != null) {

            switch (chatbotSession.getStatusReason()) {
                case FINISHED_BY_USER:
                    statusReason = "FINISHED_BY_USER";
                    break;
                case FINISHED_BY_SYSTEM_REQUEST:
                    statusReason = "FINISHED_BY_SYSTEM_REQUEST";
                    break;
                case EXPIRED:
                    statusReason = "EXPIRED";
                    break;
                case SUPERSEDED:
                    statusReason = "SUPERSEDED";
                    break;
                default:
                    statusReason = "";
                    break;
            }
        }

        chatbotSessionDescriptor.setStatusReason(statusReason);

        chatbotSessionDescriptor.setChatbotDisplayAvatar(chatbotSession.getChatbotDisplayAvatar());
        chatbotSessionDescriptor.setChatbotDisplayName(chatbotSession.getChatbotDisplayName());
        chatbotSessionDescriptor.setUserDisplayAvatar(chatbotSession.getUserDisplayAvatar());
        chatbotSessionDescriptor.setUserDisplayName(chatbotSession.getUserDisplayName());
        chatbotSessionDescriptor.setLaunchIpAddress(chatbotSession.getLaunchIpAddress());
        chatbotSessionDescriptor.setPreviousSessionIds(chatbotSession.getPreviousSessionIds());

        return chatbotSessionDescriptor;
    }

}
