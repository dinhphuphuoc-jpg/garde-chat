package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotLargeLanguageModelDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.model.enums.ConversationSource;
import edu.utah.uauthorbot.model.enums.InputMessageType;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionChunk;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;
import edu.utah.uauthorbot.model.openai.chatgpt.CompletionMessage;
import edu.utah.uauthorbot.services.chatgpt.CompletionService;
import edu.utah.uauthorbot.services.langchainserver.LangchainServerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

    @Autowired
    LangchainServerService langchainServerService;

    @Autowired
    ChatbotLargeLanguageModelService chatbotLargeLanguageModelService;

    @Autowired
    CompletionService completionService;

    @Autowired
    Pattern slotPattern;

    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public List<MessageContent> processConversation(String payloadInput, String messageLabel, ChatbotSession chatbotSession) throws ChatbotException{
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbotSession.getChatbot());

        InputMessageType messageType = identifyInputType(payloadInput);
        List<MessageContent> messageContents = new LinkedList<>();
        String targetNodeId = getNodeId(payloadInput);
        ChatNode targetChatNode = findChatNodeById(targetNodeId, chatbotDescriptor);

        if (chatbotSession.getStatus() == ChatbotSessionStatus.CLOSED)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_ALREADY_FINISHED);

        if (chatbotSession.getStatus() == ChatbotSessionStatus.CREATED)
            if (targetChatNode.isStartNode())
                this.chatbotSessionService.startSession(chatbotSession.getId());


        ChatNode lastChatNode = findLastChatNode(chatbotDescriptor, chatbotSession);

        switch (messageType) {
            case TARGET_NODE: {
                    messageContents = processTargetNode(targetChatNode, chatbotDescriptor, chatbotSession);
                }
                break;
            case TARGET_NODE_WITH_SLOT_SETTING: {
                    String slotName = getSlotName(payloadInput);
                    String slotStringValue = getSlotStringValue(payloadInput);
                    List<SlotDataEntry> slotDataList = new ArrayList<>();
                    slotDataList.add( new SlotDataEntry(slotName, slotStringValue) );
                    setDataSlotSession(chatbotSession, chatbotDescriptor, slotDataList);
                    messageContents = processTargetNode(targetChatNode, chatbotDescriptor, chatbotSession);
                }
                break;
            case LLM_FREE_TEXT:{
                    String slotName = "openchattext";
                    String slotStringValue = getSlotStringValue(payloadInput);
                    List<SlotDataEntry> slotDataList = new ArrayList<>();
                    slotDataList.add( new SlotDataEntry(slotName, slotStringValue) );
                    setDataSlotSession(chatbotSession, chatbotDescriptor, slotDataList);

                    //send message to LLM processing
                    System.out.println("should process this input. " + payloadInput);

                    //send message back to last chat node.
                    messageContents = processTargetLlmNode(lastChatNode, slotStringValue, chatbotSession);
                }

            case FREE_TEXT:
                break;
            default:
                break;
        }


        if (targetChatNode != null && targetChatNode.isFinishNode()) {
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

    private ChatNode findLastChatNode (ChatbotDescriptor chatbotDescriptor, ChatbotSession chatbotSession) {
        if (chatbotSession.getTranscriptJson() == null)
            return null;
        chatbotSession.setTranscript( serialization.deserializeFromJson(chatbotSession.getTranscriptJson(), Transcript.class) );

        List<ConversationEntry> conversationEntries = chatbotSession.getTranscript().getEntries();
        if (conversationEntries.isEmpty()) {
            return null;
        }

        //backwards for to find last node existing entry from the user
        for (int i = conversationEntries.size() - 1; i >= 0; i--) {
            ConversationEntry entry = conversationEntries.get(i);
            if (entry.getSource() != ConversationSource.USER)
                continue;

            String entryPayload = entry.getContent().getPayload();
            String presumedNodeId = getNodeId( entryPayload );
            ChatNode chatNode = findChatNodeById(presumedNodeId, chatbotDescriptor);
            if (chatNode != null)
                return chatNode;
        }
        return null;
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

    private List<MessageContent> processTargetLlmNode(ChatNode targetChatNode, String userInput, ChatbotSession chatbotSession) throws ChatbotException {

        ChatbotLargeLanguageModelDescriptor descriptor = chatbotLargeLanguageModelService.getById(targetChatNode.getLlmId(), chatbotSession.getChatbot().getId());

        String llmResponse = sendRequestToTheProperLLMSystem( descriptor, userInput, chatbotSession );//     "User says: "+ userInput +" \n llm ID: "+ llmId +" \n Chatgpt Response goes here";
        List<MessageContent> messageContents = new LinkedList<>();

        MessageContent messageContent = new MessageContent();
        messageContent.setText(llmResponse);
        messageContent.getButtons().add( buildLlmNodeButton( targetChatNode.getLlmId()) );
        messageContents.add(messageContent);
        return messageContents;
    }


    private List<MessageContent> processTargetNode(ChatNode targetChatNode, ChatbotDescriptor chatbotDescriptor, ChatbotSession chatbotSession) throws ChatbotException {
        List<MessageContent> messageContents = new LinkedList<>();

        //set the slots that are defined in the target node.
        this.setDataSlotSession(chatbotSession, chatbotDescriptor, targetChatNode.getSlotDataEntries());
        String languageCode = getLanguageCodeFromSession(chatbotSession);

        Iterator<Utterance> iterator = targetChatNode.getUtterances().stream().iterator();
        while (iterator.hasNext()) {
            Utterance utterance = iterator.next();
            MessageContent messageContent = new MessageContent();
            if ( hasValue(utterance.getProfile()) ) {
                ProfileText profileText = new ProfileText();
                profileText.setText( getUtteranceTextBasedOnLanguageSlotSelection(utterance, languageCode) );
                profileText.setProfile(utterance.getProfile());
                CustomProfileText customProfileText = new CustomProfileText(profileText);
                messageContent.setCustom( customProfileText );
            } else {
                messageContent.setText( getUtteranceTextBasedOnLanguageSlotSelection(utterance, languageCode) );
            }

            //add image if needed
            if (hasValue( utterance.getMediaName() )) {
                String languageParam = hasValue(languageCode) ? "?language=" + languageCode : "";
                messageContent.setImage( "/media/" + chatbotDescriptor.getId() + "/" + utterance.getMediaName() + languageParam );
            }

            //if last utterance, we add buttons
            if (!iterator.hasNext()) {
                messageContent.getButtons().addAll( buildButtonsList(targetChatNode, chatbotDescriptor, languageCode) );
            }

            if (targetChatNode.isLlmNode()) {
                messageContent.getButtons().add( buildLlmNodeButton( targetChatNode.getLlmId()) );
            }

            messageContents.add(messageContent);
        }

        //now before we send the message back, we replace the utterances in curly brackets by its respective slot value
        processMessageContentsSlots(messageContents, chatbotSession);

        return messageContents;
    }

    private void processMessageContentsSlots(List<MessageContent> messageContents, ChatbotSession chatbotSession) {
        chatbotSession.setDataSlots( serialization.deserializeFromJson(chatbotSession.getDataSlotsJson(), Map.class ));

        for (MessageContent messageContent : messageContents) {
            if (messageContent.getText() != null)
                messageContent.setText( replaceStringWithSlotValue(messageContent.getText(), chatbotSession) );
            if (messageContent.getCustom() != null) {
                String nonSlotTreatedString = messageContent.getCustom().getProfileText().getText();
                String slotTreatedString = replaceStringWithSlotValue(nonSlotTreatedString, chatbotSession);
                messageContent.getCustom().getProfileText().setText( slotTreatedString );
            }
        }
    }

    private String replaceStringWithSlotValue(String inputString, ChatbotSession chatbotSession) {
        Matcher matcher = slotPattern.matcher(inputString);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String placeholder = matcher.group(1);
            String replacement = (String) chatbotSession.getDataSlots().get(placeholder);
            if (replacement != null) {
                matcher.appendReplacement(result, replacement);
            }
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private String sendRequestToTheProperLLMSystem(ChatbotLargeLanguageModelDescriptor descriptor, String userText, ChatbotSession chatbotSession) {
        String llmResponse = "";
        try {

            switch (descriptor.getLlmType()) {
                case CHATGPT: {
                    ChatCompletionRequest completion;
                    completion = descriptor.getChatGptCompletion();
                    completion.getMessages().addAll(buildCompletionMessagesFromTranscript(chatbotSession.getTranscript()));
                    CompletionMessage cm = new CompletionMessage();
                    cm.setRole("user");
                    cm.setContent(userText);
                    completion.getMessages().add(cm);
                    completion.setUser(chatbotSession.getId());
                    ChatCompletionChunk completionChunk = completionService.postCompletion(completion, chatbotSession.getChatbot().getOpenAiApiKey());
                    llmResponse = completionChunk.getChoices().get(0).getMessage().getContent();
                }
                break;
                case LOCAL_KNOWLEDGE: {
                    ChatCompletionRequest completion;
                    completion = descriptor.getChatGptCompletion();
                    completion.getMessages().addAll(buildCompletionMessagesFromTranscript(chatbotSession.getTranscript()));
                    CompletionMessage cm = new CompletionMessage();
                    cm.setRole("user");
                    cm.setContent(userText);
                    completion.getMessages().add(cm);
                    completion.setUser(chatbotSession.getId());

                    llmResponse = langchainServerService.postCompletion(completion, descriptor.getLocalKnowledgeName(), descriptor.isRestrictToLocalKnowledgeOnly(), chatbotSession.getChatbot().getOpenAiApiKey(), chatbotSession.getChatbot().getId());
                }
                break;
                case CHATGPT_LEGACY:
                    llmResponse = completionService.postCompletionLegacy(descriptor.getChatGptCompletionLegacy(), chatbotSession.getChatbot().getOpenAiApiKey());
                    break;
                case GOOGLE_BARD:
                    llmResponse = "GOOGLE BARD NOT YET SUPPORTED";
                    break;
                case GOOGLE_PALM:
                    llmResponse = "GOOGLE PALM NOT YET SUPPORTED";
                    break;
                default:
                    break;
            }
        } catch (Exception ex) {
            logger.error("Error at running the Large Language request for " + descriptor.getLlmType(), ex);
        }
        return  llmResponse;
    }

    private List<CompletionMessage> buildCompletionMessagesFromTranscript(Transcript transcript) {
        List<CompletionMessage> completionMessages = new ArrayList<>();
        for (ConversationEntry conversationEntry : transcript.getEntries()) {
            CompletionMessage completionMessage =  new CompletionMessage();
            String role = conversationEntry.getSource().getSource();
            if (role.equals("USER"))
                role = "user";
            else if (role.equals("CHATBOT"))
                role = "assistant";
            else
                continue;
            if (conversationEntry.getContent() == null || conversationEntry.getContent().getText() == null)
                continue;
            completionMessage.setRole( role );
            completionMessage.setContent(conversationEntry.getContent().getText());
            completionMessages.add(completionMessage);
        }
//        transcript.getEntries().get(0)
        return completionMessages;
    }


    private MessageButton buildLlmNodeButton(String llmId) {
        MessageButton button = new MessageButton();
        button.setTitle("FREE_TEXT_ENTRY");
        button.setPayload("/rule-llm-" + llmId + "{\"openchattext\":\"FREE_TEXT_ENTRY\"}");
        return button;
    }

    private String getLanguageCodeFromSession(ChatbotSession chatbotSession) {
        Map<String, Object> slotMap = (Map<String, Object>)serialization.deserializeFromJson( chatbotSession.getDataSlotsJson(), Map.class );
        return (String)slotMap.get("language");
    }


    private String getUtteranceTextBasedOnLanguageSlotSelection(Utterance utterance, String languageCode) {
        String defaultUtterance = utterance.getUtteranceText();
        if ( hasValue( languageCode ) ) {
            for (AlternateLanguageEntry alternateLanguageEntry : utterance.getAlternateLanguageArray()) {
                if (!languageCode.equals(alternateLanguageEntry.getCode()))
                    continue;
                return alternateLanguageEntry.getValue();
            }
        }
        return defaultUtterance;
    }

    private String getNodeTransitionTextBasedOnLanguageSlotSelection(NodeTransition nodeTransition, String languageCode) {
        String defaultText = nodeTransition.getText();

        if ( hasValue(languageCode)) {
            for (AlternateLanguageEntry alternateLanguageEntry : nodeTransition.getAlternateLanguageLabelArray()) {
                if (!languageCode.equals(alternateLanguageEntry.getCode()))
                    continue;
                return alternateLanguageEntry.getValue();
            }
        }
        return defaultText;
    }

    private String getDataSlotOptionTextBasedOnLanguageSlotSelection(DataSlotOption dataSlotOption, String languageCode) {
        String defaultText = dataSlotOption.getLabel();

        if ( hasValue( languageCode )) {
            for (AlternateLanguageEntry alternateLanguageEntry : dataSlotOption.getAlternateLanguageLabelArray()) {
                if (!languageCode.equals(alternateLanguageEntry.getCode()))
                    continue;
                return alternateLanguageEntry.getValue();
            }
        }
        return defaultText;
    }


    private List<MessageButton> buildButtonsList(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor, String languageCode) {
        List<NodeTransition> outboundTransitions = findOutboundTransitions(chatNode, chatbotDescriptor);
        List<MessageButton> messageButtons = new LinkedList<>();

        Collections.sort(outboundTransitions, Comparator.comparing(NodeTransition::getSequence));

        outboundTransitions.forEach( nodeTransition -> {

            //ADD slot value on payload if any
            if (hasValue( nodeTransition.getDataSlot())) {
                nodeTransition.getDataSlotOptions().forEach( dataSlotOption -> {
                    MessageButton messageButton = new MessageButton();
                    messageButton.setTitle( getDataSlotOptionTextBasedOnLanguageSlotSelection( dataSlotOption, languageCode) /*dataSlotOption.getLabel()*/);
                    messageButton.setProfile(nodeTransition.getProfile());
                    messageButton.setPayload("/" + nodeTransition.getTargetId() + "{\""+ nodeTransition.getDataSlot() + "\":\""+ dataSlotOption.getValue() +"\"}");
                    messageButtons.add(messageButton);
                });
            } else {
                MessageButton messageButton = new MessageButton();
                messageButton.setTitle( getNodeTransitionTextBasedOnLanguageSlotSelection( nodeTransition, languageCode ) );
                messageButton.setProfile(nodeTransition.getProfile());
                messageButton.setPayload("/" + nodeTransition.getTargetId());
                messageButtons.add(messageButton);
            }
        });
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
        if (messageInput.startsWith("/rule-llm-")) {
            return InputMessageType.LLM_FREE_TEXT;
        } else if (messageInput.startsWith("/")) {
            //for now it is just node target. we will address slot setting later
            if (messageInput.indexOf("{") > 1 && messageInput.indexOf("}") > 1)
                return InputMessageType.TARGET_NODE_WITH_SLOT_SETTING;
            return InputMessageType.TARGET_NODE;

        } else {
            return InputMessageType.FREE_TEXT;
        }
    }

    private ChatNode findChatNodeById(String chatnodeId, ChatbotDescriptor chatbotDescriptor) {
        if (chatnodeId == null)
            return null;

        Optional<ChatNode> optionalChatNode =  chatbotDescriptor.getChatNodes().stream()
                .filter( chatNode -> chatnodeId.equals(chatNode.getId()) )
                .findAny();
        if (optionalChatNode.isEmpty())
            return null;
        return optionalChatNode.get();
    }


}
