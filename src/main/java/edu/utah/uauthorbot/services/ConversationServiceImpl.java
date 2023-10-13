package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.InputMessageType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ConversationServiceImpl implements ConversationService {

    @Autowired
    DescriptorService descriptorService;

    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public List<MessageContent> processConversation(String conversationInput, ChatbotSession chatbotSession) {


        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbotSession.getChatbot());

        InputMessageType messageType = identifyInputType(conversationInput);
        List<MessageContent> messageContents = new LinkedList<>();
        switch (messageType) {
            case TARGET_NODE: {
                String targetNodeId = conversationInput.substring(1);
                ChatNode chatNode = findChatNodeById(targetNodeId, chatbotDescriptor);
                messageContents = processTargetNode(chatNode, chatbotDescriptor);

                }
                break;
            case TARGET_NODE_WITH_SLOT_SETTING:
                break;
            case FREE_TEXT:
                break;
            default:
                break;
        }
        return messageContents;
    }


    private List<MessageContent> processTargetNode(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor) {
        List<MessageContent> messageContents = new LinkedList<>();
        chatbotDescriptor.getNodeTransitions().get(0).getSourceId();

        Iterator<Utterance> iterator = chatNode.getUtterances().stream().iterator();
        while (iterator.hasNext()) {
            Utterance utterance = iterator.next();
            MessageContent messageContent = new MessageContent();
            if (utterance.getProfile() != null && !utterance.getProfile().trim().isEmpty()) {
                ProfileText profileText = new ProfileText();
                profileText.setText( utterance.getUtteranceText() );
                profileText.setProfile(utterance.getProfile());
                CustomProfileText customProfileText = new CustomProfileText(profileText);
                messageContent.setCustom( customProfileText );
            } else {
                messageContent.setText(utterance.getUtteranceText());
            }

            //if last utterance, we add buttons
            if (!iterator.hasNext()) {
                messageContent.getButtons().addAll( buildButtonsList(chatNode, chatbotDescriptor) );
            }
            messageContents.add(messageContent);
        }
        return messageContents;
    }

    private List<MessageButton> buildButtonsList(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor) {
        List<NodeTransition> outboundTransitions = getOutboundTransitions(chatNode, chatbotDescriptor);
        List<MessageButton> messageButtons = new LinkedList<>();

        Collections.sort(outboundTransitions, Comparator.comparing(NodeTransition::getSequence));

        outboundTransitions.forEach( nodeTransition -> {
            MessageButton messageButton = new MessageButton();
            messageButton.setTitle( nodeTransition.getText() );
            messageButton.setPayload( "/" + nodeTransition.getTargetId() );
            messageButton.setProfile(nodeTransition.getProfile());
            messageButtons.add(messageButton);
        } );
        return messageButtons;
    }

    private List<NodeTransition> getOutboundTransitions(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor) {
        return chatbotDescriptor.getNodeTransitions()
                .stream()
                .filter( nodeTransition -> nodeTransition.getSourceId().equals(chatNode.getId()) )
                .collect(Collectors.toList());
    }


    /**
     * This method identifies what kind of input it is. it can be node target, free text, node target with slot setting.
      * @return
     */
    private InputMessageType identifyInputType(String messageInput) {
        if (messageInput.startsWith("/")) {
            //for now it is just node target. we will address slot setting later
            return InputMessageType.TARGET_NODE;
        } else {
            return InputMessageType.FREE_TEXT;
        }
    }

    private ChatNode findChatNodeById(String chatnodeId, ChatbotDescriptor chatbotDescriptor) {
        Optional<ChatNode> optionalChatNode =  chatbotDescriptor.getChatNodes().stream().filter( chatNode -> chatnodeId.equals(chatNode.getId()) ).findAny();
        if (optionalChatNode.isEmpty())
            return null;
        return optionalChatNode.get();
    }


}
