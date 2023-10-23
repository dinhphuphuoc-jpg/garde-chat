package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.model.enums.ConversationSource;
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

    @Autowired
    ChatbotSessionService chatbotSessionService;

    @Autowired
    Serialization serialization;

    @Autowired
    CallbackService callbackService;

    @Autowired
    SftpService sftpService;

    @Autowired
    TranscriptService transcriptService;

    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public List<MessageContent> processConversation(String payloadInput, String messageLabel, ChatbotSession chatbotSession) throws ChatbotException{


        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbotSession.getChatbot());

        InputMessageType messageType = identifyInputType(payloadInput);
        List<MessageContent> messageContents = new LinkedList<>();
        String targetNodeId = getNodeId(payloadInput);
        ChatNode chatNode = findChatNodeById(targetNodeId, chatbotDescriptor);

        if (chatNode.isStartNode())
            this.chatbotSessionService.startSession(chatbotSession.getId());

        if (chatbotSession.getStatus() == ChatbotSessionStatus.CLOSED)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_ALREADY_FINISHED);

        switch (messageType) {
            case TARGET_NODE: {
                    messageContents = processTargetNode(chatNode, chatbotDescriptor, chatbotSession);
                }
                break;
            case TARGET_NODE_WITH_SLOT_SETTING: {
                    String slotName = getSlotName(payloadInput);
                    String slotStringValue = getSlotStringValue(payloadInput);
                    List<SlotDataEntry> slotDataList = new ArrayList<>();
                    slotDataList.add( new SlotDataEntry(slotName, slotStringValue) );
                    setDataSlotSession(chatbotSession, chatbotDescriptor, slotDataList);
                    messageContents = processTargetNode(chatNode, chatbotDescriptor, chatbotSession);
                }
                break;
            case FREE_TEXT:
                break;
            default:
                break;
        }


        if (chatNode.isFinishNode()) {
            callbackService.addToCallbackQueue(chatbotSession.getId());
            sftpService.addToSftpQueue(chatbotSession.getId());
            MessageContent messageContent = new MessageContent("/end_chat");
            messageContents.add(messageContent);
            //persist to conversation history
            transcriptService.appendConversationToTranscript(chatbotSession, payloadInput, messageLabel, messageContents);
            this.chatbotSessionService.finishSession(chatbotSession.getId(), ChatbotSessionStatusReason.FINISHED_BY_USER);
        } else {
            //persist to conversation history
            transcriptService.appendConversationToTranscript(chatbotSession, payloadInput, messageLabel, messageContents);
        }

        return messageContents;
    }


    private List<String> findPayloadHistory(ChatbotSession chatbotSession) {
        Transcript transcript = serialization.deserializeFromJson(chatbotSession.getTranscriptJson(), Transcript.class);
        List<String> payloadHistory = new LinkedList<>();

        for (ConversationEntry entry : transcript.getEntries()) {
            if (entry.getSource() == ConversationSource.CHATBOT)
                continue;
            String payload = entry.getContent().getPayload();
            payloadHistory.add(payload);
        }
        return payloadHistory;
    }

    private String getSlotName(String conversationInput) {
        int indexOpenCurlyBracket = conversationInput.indexOf("{");
        int indexCloseCurlyBracket = conversationInput.indexOf("}");
        if (indexCloseCurlyBracket < 0 || indexOpenCurlyBracket < 0) {
            logger.error("Unable to find slot name");
            return null;
        }

        String slotString = conversationInput.substring(indexOpenCurlyBracket+1, indexCloseCurlyBracket);

        int indexOfFirstColum = slotString.indexOf(":");
        String slotName = slotString.substring(0, indexOfFirstColum);
        slotName = slotName.replace("\"", "");
        return slotName;
    }

    private String getSlotStringValue(String conversationInput) {
        int indexOpenCurlyBracket = conversationInput.indexOf("{");
        int indexCloseCurlyBracket = conversationInput.indexOf("}");
        if (indexCloseCurlyBracket < 0 || indexOpenCurlyBracket < 0) {
            logger.error("Unable to find slot name");
            return null;
        }

        String slotString = conversationInput.substring(indexOpenCurlyBracket+1, indexCloseCurlyBracket);

        int indexOfFirstColum = slotString.indexOf(":");
        String slotValue = slotString.substring(indexOfFirstColum+1, slotString.length());
        slotValue = slotValue.replace("\"", "");
        return slotValue;
    }


    private String getNodeId(String conversationInput) {
        String nodeId = null;
        if (conversationInput.startsWith("/") && (!conversationInput.contains("{") &&  !conversationInput.contains("}")) ) {
            nodeId = conversationInput.substring(1);
        } else if (conversationInput.startsWith("/") && (conversationInput.contains("{") &&  conversationInput.contains("}")) ) {
            int indexOpenCurlyBracket = conversationInput.indexOf("{");
            nodeId =  conversationInput.substring(1, indexOpenCurlyBracket);
        } else {
            logger.error("Unable to read the target node from conversation index.");
        }
        return nodeId;
    }


    /**
     * 1. This method needs to check if the slot is present in the chatbot.
     * 2. Then it checks the data type of the slot so it can populate
     * 3. Then it transforms the slotStringValue to the proper datatype (e.g numeric, string or date)
     * @param chatbotSession
     * @param chatbotDescriptor
     */
    private void setDataSlotSession(ChatbotSession chatbotSession, ChatbotDescriptor chatbotDescriptor, List<SlotDataEntry> slotDataEntries) throws ChatbotException {
        Map<String, Object> slotMap = (Map<String, Object>)serialization.deserializeFromJson( chatbotSession.getDataSlotsJson(), Map.class );
        boolean slotsUpdated = false;
        for(SlotDataEntry slotDataEntry : slotDataEntries) {
            String slotName = slotDataEntry.getName();
            String slotStringValue = slotDataEntry.getValue();

            chatbotSession.setDataSlots( slotMap );
            Optional<DataSlot> dataSlotOptional = chatbotDescriptor.getProperties().getDataSlots()
                    .stream()
                    .filter( dataSlot -> dataSlot.getName().equals(slotName) )
                    .findAny();
            if (!dataSlotOptional.isPresent()) {
                logger.error("Unable to set data slot value. Data slot not found for name: " + slotName);
                return;
            }
            DataSlot dataSlot = dataSlotOptional.get();

            switch (dataSlot.getDataType()) {
                case BOOLEAN:
                    chatbotSession.getDataSlots().put(slotName, Boolean.valueOf(slotStringValue));
                    break;
                case NUMERIC:
                    chatbotSession.getDataSlots().put(slotName, Double.valueOf(slotStringValue));
                    break;
                default:
                    chatbotSession.getDataSlots().put(slotName, slotStringValue);
                    break;
            }
            slotsUpdated = true;
        };

        if (slotsUpdated) {
            this.chatbotSessionService.updateDataSlotsOnly(chatbotSession.getId(), this.serialization.serializePojo(chatbotSession.getDataSlots()));
        }

    }


    private List<MessageContent> processTargetNode(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor, ChatbotSession chatbotSession) throws ChatbotException {
        List<MessageContent> messageContents = new LinkedList<>();
        chatbotDescriptor.getNodeTransitions().get(0).getSourceId();

        //set the slots that are defined in the target node.
        this.setDataSlotSession(chatbotSession, chatbotDescriptor, chatNode.getSlotDataEntries());

        Iterator<Utterance> iterator = chatNode.getUtterances().stream().iterator();
        while (iterator.hasNext()) {
            Utterance utterance = iterator.next();
            MessageContent messageContent = new MessageContent();
            if ( hasValue(utterance.getProfile()) ) {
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
        List<NodeTransition> outboundTransitions = findOutboundTransitions(chatNode, chatbotDescriptor);
        List<MessageButton> messageButtons = new LinkedList<>();

        Collections.sort(outboundTransitions, Comparator.comparing(NodeTransition::getSequence));

        outboundTransitions.forEach( nodeTransition -> {

            //ADD slot value on payload if any
            if (hasValue( nodeTransition.getDataSlot())) {
                nodeTransition.getDataSlotOptions().forEach( dataSlotOption -> {
                    MessageButton messageButton = new MessageButton();
                    messageButton.setTitle(dataSlotOption.getLabel());
                    messageButton.setProfile(nodeTransition.getProfile());
                    messageButton.setPayload("/" + nodeTransition.getTargetId() + "{\""+ nodeTransition.getDataSlot() + "\":\""+ dataSlotOption.getValue() +"\"}");
                    messageButtons.add(messageButton);
                } );

            } else {
                MessageButton messageButton = new MessageButton();
                messageButton.setTitle( nodeTransition.getText() );
                messageButton.setProfile(nodeTransition.getProfile());
                messageButton.setPayload("/" + nodeTransition.getTargetId());
                messageButtons.add(messageButton);
            }

        } );
        return messageButtons;
    }

    private List<NodeTransition> findOutboundTransitions(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor) {
        return chatbotDescriptor.getNodeTransitions()
                .stream()
                .filter( nodeTransition -> nodeTransition.getSourceId().equals(chatNode.getId()) )
                .collect(Collectors.toList());
    }

    private boolean hasValue(String valueString) {
        if (valueString == null)
            return false;
        if (valueString.trim().isEmpty() || valueString.trim().isBlank())
            return false;
        return true;
    }


    /**
     * This method identifies what kind of input it is. it can be node target, free text, node target with slot setting.
      * @return
     */
    private InputMessageType identifyInputType(String messageInput) {
        if (messageInput.startsWith("/")) {
            //for now it is just node target. we will address slot setting later
            if (messageInput.indexOf("{") > 1 && messageInput.indexOf("}") > 1)
                return InputMessageType.TARGET_NODE_WITH_SLOT_SETTING;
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
