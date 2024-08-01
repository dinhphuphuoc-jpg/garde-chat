package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.OpenAiAssistantDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.model.enums.InputMessageType;
import edu.utah.uauthorbot.model.openai.chatgpt.OpenAiThread;
import edu.utah.uauthorbot.services.openai.OpenAiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ConversationServiceImpl implements ConversationService {
    private final DescriptorService descriptorService;
    private final ChatbotSessionService chatbotSessionService;
    private final CallbackService callbackService;
    private final SftpService sftpService;
    private final TranscriptService transcriptService;
    private final AssistantService assistantService;
    private final OpenAiService openAiService;
    private final Pattern slotPattern;

    @Value("#{${uauthorbot.default-message-for-mapped-buttons-map}}")
    private Map<String, String> defaultMessageForMappedButtonsMap;

    @Value("#{${uauthorbot.default-message-for-invalid-option-map}}")
    private Map<String, String> defaultMessageForInvalidOptionMap;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public ConversationServiceImpl(
            DescriptorService descriptorService,
            ChatbotSessionService chatbotSessionService,
            CallbackService callbackService,
            SftpService sftpService,
            TranscriptService transcriptService,
            AssistantService assistantService,
            OpenAiService openAiService,
            Pattern slotPattern) {
        this.descriptorService = descriptorService;
        this.chatbotSessionService = chatbotSessionService;
        this.callbackService = callbackService;
        this.sftpService = sftpService;
        this.transcriptService = transcriptService;
        this.assistantService = assistantService;
        this.openAiService = openAiService;
        this.slotPattern = slotPattern;

    }


    /**
     * This method process the conversation by parsing the payload.
     * 1. If the payload starts with a forward slash "/" the
     * method will try to find the target node and if the target node is a valid transition, if not the system stays in the
     * current node and tells the user that input is not valid.
     * 1.1. If the payload is a transition to a valid node
     * 1.1.1. The system checks if the target node id is followed by a slot setting, if so, the system sets the slots value
     * and navigates to the next node.
     * 2. if the payload does not fit the conditions defined on the item 1, then it will be considered a free text node
     * and will be treated as followed
     * 2.1. If input can be converted to a non-zero positive integer and chatbot accepts mapped transitions
     * 2.1.1. the system finds a transition that corresponds to the mapped input, if so, navigates to the next transition
     * if not returns invalid option
     * 2.2. If the input doesn't fit the conditions on 2.1 the input is treated as a free text. Free text will be handled
     * by an LLM assistant, if present, if not the chatbot will reply invalid option.
     * 3. if any output is invalid option, the target node is going to be the same as the last navigated node.
     * 4. the system persists the content in the conversation transcript
     *
     * @param payloadInput
     * @param messageLabel
     * @param chatbotSession
     * @return
     * @throws ChatbotException
     */
    @Override
    public List<MessageContent> processConversation(String payloadInput, String messageLabel, ChatbotSession chatbotSession) throws ChatbotException {
        //PRE-process

        this.chatbotSessionService.startSessionIfNeeded(chatbotSession.getId());

        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbotSession.getChatbot());
        ChatNode lastChatNode = findLastChatNode(chatbotDescriptor, chatbotSession);
        InputMessageType messageType = identifyInputType(payloadInput);
        List<MessageContent> returnMessageContents = new LinkedList<>();

        String targetNodeId = null;
        ChatNode targetChatNode = null;
        boolean processFreeText = false;

        //checks if target node is an initial node
        if (lastChatNode == null) {
            if (!this.isValidInitialNode(getNodeIdFromPayload(payloadInput), chatbotDescriptor, messageType)) {
                MessageContent messageContent = new MessageContent("/end_chat");
                messageContent.setText("Initial chatnode (initial intent) not defined.");
                returnMessageContents.add(messageContent);
                return returnMessageContents;
            }
        }

        switch (messageType) {
            case TARGET_NODE:
                targetNodeId = getNodeIdFromPayload(payloadInput);
                targetChatNode = findChatNodeById(targetNodeId, chatbotDescriptor);
                break;
            case TARGET_NODE_WITH_SLOT_SETTING:
                targetNodeId = getNodeIdFromPayload(payloadInput);
                setDataSlotsFromPayload(payloadInput, chatbotSession, chatbotDescriptor);
                targetChatNode = findChatNodeById(targetNodeId, chatbotDescriptor);
                break;
            case FREE_TEXT:
                processFreeText = true;
                targetChatNode = lastChatNode;
                break;
            case RULE_LLM_FREE_TEXT: //this is supposed to be removed soon
                processFreeText = true;
                targetChatNode = lastChatNode;
                break;
            default:
                break;
        }

        //now let's process the target node
        if (processFreeText) {
            targetChatNode = this.processFreeTextEntry(targetChatNode, payloadInput, chatbotDescriptor, chatbotSession, returnMessageContents);
        } else {
            returnMessageContents = processTargetNode(targetChatNode, chatbotDescriptor, chatbotSession);
        }

        //persist to conversation history
        transcriptService.appendConversationToTranscript(chatbotSession, payloadInput, messageLabel, returnMessageContents, targetChatNode);

        if (targetChatNode != null && targetChatNode.isCallbackTriggerNode()) {
            callbackService.addToCallbackQueue(chatbotSession.getId(), targetChatNode.getTriggerNodeDelay());
        }

        //check if we need to close the session.
        this.closeChatbotSessionIfNeeded(chatbotSession, targetChatNode, returnMessageContents);


        return returnMessageContents;


//        //if the message is to navigate to a node, the payload starts with forward slash "/", otherwise is just a free text
//         getNodeIdFromPayload(payloadInput);
//
//        if (messageType == InputMessageType.FREE_TEXT) {
//            if (isStringAnInteger(payloadInput)) {
//                //now we want to assess, what free text is. can the free text be mapped to a target node.
//                //1. get the list of message buttons from the last chatnode.
//                //2. if the payload input is 1, the target node is the node from message button one, 2 the target node is message button 2, and so on.
//                List<MessageButton> messageButtons = buildButtonsList(chatbotSession, lastChatNode, chatbotDescriptor);
//                messageButtons = messageButtons.stream().filter(messageButton -> !"FREE_TEXT_ENTRY".equals(messageButton.getTitle())).collect(Collectors.toList());
//                int buttonIndex = Integer.parseInt(payloadInput) - 1;
//                if (buttonIndex >= 0 && buttonIndex < messageButtons.size()) {
//                    MessageButton mappedMessageButton = messageButtons.get(buttonIndex);
//
//                    String buttonPayload = mappedMessageButton.getPayload();
//                    //adjust the message type
//                    messageType = identifyInputType(buttonPayload);
//                    messageLabel = payloadInput;
//                    targetNodeId = getNodeIdFromPayload( buttonPayload );
//                    payloadInput = buttonPayload;
//                }
//            }
//        }
//
//
//        //PROCESS
//        ChatNode targetChatNode = findChatNodeById(targetNodeId, chatbotDescriptor);
//
//        if (chatbotSession.getStatus() == ChatbotSessionStatus.CLOSED)
//            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_ALREADY_FINISHED);
//
//        if (chatbotSession.getStatus() == ChatbotSessionStatus.CREATED)
//            if (targetChatNode.isStartNode())
//                this.chatbotSessionService.startSession(chatbotSession.getId());
//
//        //if target node is null, we need to send tell the user we don't recognize the input and send the buttons again.
//        if (targetChatNode == null) {
//            return processInvalidTargetNode(payloadInput, lastChatNode, chatbotSession, chatbotDescriptor);
//        }
//
//        //clean threadId if necessary
//        if (!targetNodeId.startsWith("rule-llm"))
//            setValueForOpenAiThreadId(null, chatbotSession, chatbotDescriptor);
//
//        switch (messageType) {
//            case TARGET_NODE: {
//                    messageContents = processTargetNode(targetChatNode, chatbotDescriptor, chatbotSession);
//                }
//                break;
//            case TARGET_NODE_WITH_SLOT_SETTING: {
//                    String slotName = getSlotName(payloadInput);
//                    String slotStringValue = getSlotStringValue(payloadInput);
//                    List<SlotDataEntry> slotDataList = new ArrayList<>();
//                    slotDataList.add( new SlotDataEntry(slotName, slotStringValue) );
//                    setDataSlotSession(chatbotSession, chatbotDescriptor, slotDataList);
//                    messageContents = processTargetNode(targetChatNode, chatbotDescriptor, chatbotSession);
//                }
//                break;
//            case RULE_LLM_FREE_TEXT:{
//                    String slotName = "openchattext";
//                    String slotStringValue = getSlotStringValue(payloadInput);
//                    List<SlotDataEntry> slotDataList = new ArrayList<>();
//                    slotDataList.add( new SlotDataEntry(slotName, slotStringValue) );
//                    setDataSlotSession(chatbotSession, chatbotDescriptor, slotDataList);
//
//                    //send message back to last chat node.
//                    messageContents = processTargetAiAssistantNode(lastChatNode, chatbotDescriptor, slotStringValue, chatbotSession);
//            }
//
//            case FREE_TEXT:
//                break;
//            default:
//                break;
//        }
//
//        if (targetChatNode != null && targetChatNode.isFinishNode()) {
//            callbackService.addToCallbackQueue(chatbotSession.getId(), 0);
//            sftpService.addToSftpQueue(chatbotSession.getId());
//            MessageContent messageContent = new MessageContent("/end_chat");
//            messageContents.add(messageContent);
//            //persist to conversation history
//            transcriptService.appendConversationToTranscript(chatbotSession, payloadInput, messageLabel, messageContents);
//            this.chatbotSessionService.finishSession(chatbotSession.getId(), ChatbotSessionStatusReason.FINISHED_BY_USER);
//        } else {
//            if (targetChatNode != null && targetChatNode.isCallbackTriggerNode()) {
//                callbackService.addToCallbackQueue(chatbotSession.getId(), targetChatNode.getTriggerNodeDelay());
//            }
//
//            //persist to conversation history
//            transcriptService.appendConversationToTranscript(chatbotSession, payloadInput, messageLabel, messageContents);
//        }
//
//        return messageContents;
    }

    private boolean isValidInitialNode(String nodeId, ChatbotDescriptor descriptor, InputMessageType messageType) {
        if (messageType != InputMessageType.TARGET_NODE)
            return false;
        ChatNode chatNode = findChatNodeById(nodeId, descriptor);
        if (chatNode == null) {
            return false;
        }
        return chatNode.isStartNode();
    }

    private ChatNode processFreeTextEntry(ChatNode chatNode, String payload, ChatbotDescriptor chatbotDescriptor, ChatbotSession chatbotSession, List<MessageContent> messageContents) throws ChatbotException {
        if (isStringAnInteger(payload) && chatbotSession.getAllowMappedTransitionInput() != null && chatbotSession.getAllowMappedTransitionInput() ) {

            //now we want to assess, what free text is. can the free text be mapped to a target node.
            //1. get the list of message buttons from the last chatnode.
            //2. if the payload input is 1, the target node is the node from message button one, 2 the target node is message button 2, and so on.
            List<MessageButton> messageButtons = buildButtonsList(chatbotSession, chatNode, chatbotDescriptor);
            messageButtons = messageButtons.stream().filter(messageButton -> !"FREE_TEXT_ENTRY".equals(messageButton.getTitle())).collect(Collectors.toList());
            int buttonIndex = Integer.parseInt(payload) - 1;
            if (buttonIndex >= 0 && buttonIndex < messageButtons.size()) {
                MessageButton mappedMessageButton = messageButtons.get(buttonIndex);
                String buttonPayload = mappedMessageButton.getPayload();
                //adjust the message type
                String targetNodeId = getNodeIdFromPayload(buttonPayload);
                ChatNode targetChatNode = findChatNodeById(targetNodeId, chatbotDescriptor);
                if (targetChatNode != null)
                    messageContents.addAll(  processTargetNode(targetChatNode, chatbotDescriptor, chatbotSession) );
                else
                    messageContents.addAll (processInvalidTargetNode(payload, chatNode, chatbotSession, chatbotDescriptor));
                return targetChatNode;
            } else {
                messageContents.addAll (processInvalidTargetNode(payload, chatNode, chatbotSession, chatbotDescriptor));
            }
        } else if ( chatNode.isAiAssistantNode() ) { //let's process the AI node
            messageContents.addAll( processTargetAiAssistantNode(chatNode, chatbotDescriptor, payload, chatbotSession) );

        } else {
            messageContents.addAll (processInvalidTargetNode(payload, chatNode, chatbotSession, chatbotDescriptor));
        }
        return chatNode;
    }


    private void closeChatbotSessionIfNeeded(ChatbotSession chatbotSession, ChatNode chatNode, List<MessageContent> messageContents) throws ChatbotException {
        if (chatNode == null || !chatNode.isFinishNode())
            return;
        callbackService.addToCallbackQueue(chatbotSession.getId(), 0);
        sftpService.addToSftpQueue(chatbotSession.getId());
        MessageContent messageContent = new MessageContent("/end_chat");
        messageContents.add(messageContent);
        this.chatbotSessionService.finishSession(chatbotSession.getId(), ChatbotSessionStatusReason.FINISHED_BY_USER);
    }

    private void setDataSlotsFromPayload(String payload, ChatbotSession chatbotSession, ChatbotDescriptor chatbotDescriptor) throws ChatbotException {
        String slotName = getSlotName(payload);
        String slotStringValue = getSlotStringValue(payload);
        List<SlotDataEntry> slotDataList = new ArrayList<>();
        slotDataList.add( new SlotDataEntry(slotName, slotStringValue) );
        setDataSlotSession(chatbotSession, chatbotDescriptor, slotDataList);
    }

    private List<MessageContent> processInvalidTargetNode(String payloadInput, ChatNode lastChatNode, ChatbotSession chatbotSession, ChatbotDescriptor chatbotDescriptor) {
        List<MessageContent> messageContentList =  new ArrayList<>();
        MessageContent errorMessageContent = new MessageContent();
        String errorMessage = this.getMessageFromMap(this.defaultMessageForInvalidOptionMap, getLanguageCodeFromSession(chatbotSession));
        errorMessageContent.setText(errorMessage + "<br>");
        messageContentList.add(errorMessageContent);

        List<MessageButton> messageButtons = buildButtonsList(chatbotSession, lastChatNode, chatbotDescriptor);
        this.addOfferOfMappedTransitionsIfNeeded(messageContentList, chatbotSession, lastChatNode, messageButtons);
        messageContentList.get(messageContentList.size()-1).setButtons(messageButtons);

        transcriptService.appendConversationToTranscript(chatbotSession, payloadInput, payloadInput, messageContentList, lastChatNode);
        return messageContentList;
    }

    /**
     * Checks if a given string is an integer.
     *
     * @param input The string to be checked.
     * @return true if the string is an integer, false otherwise.
     */
    private boolean isStringAnInteger(String input) {
        Pattern integerPattern = Pattern.compile("\\d+");
        Matcher integerMatcher = integerPattern.matcher(input);
        return integerMatcher.matches();
    }

    private ChatNode findLastChatNode (ChatbotDescriptor chatbotDescriptor, ChatbotSession chatbotSession) {
        if (chatbotSession.getTranscript() == null)
            return null;

        List<ConversationEntry> conversationEntries = chatbotSession.getTranscript().getEntries();
        if (conversationEntries.isEmpty()) {
            return null;
        }

        //backwards for to find last node existing entry from the user
        for (int i = conversationEntries.size() - 1; i >= 0; i--) {
            ConversationEntry entry = conversationEntries.get(i);
            if (entry.getChatNodeId() == null)
                continue;

            ChatNode chatNode = findChatNodeById(entry.getChatNodeId(), chatbotDescriptor);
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


    private String getNodeIdFromPayload(String conversationInput) {
        if (conversationInput == null)
            return  null;
        if (conversationInput.startsWith("/") && (!conversationInput.contains("{") &&  !conversationInput.contains("}")) ) {
            return conversationInput.substring(1);
        } else if (conversationInput.startsWith("/") && (conversationInput.contains("{") &&  conversationInput.contains("}")) ) {
            int indexOpenCurlyBracket = conversationInput.indexOf("{");
            return conversationInput.substring(1, indexOpenCurlyBracket);
        }
        logger.info("Unable to read the target node from conversation index.");
        return null;
    }


    /**
     * 1. This method needs to check if the slot is present in the chatbot.
     * 2. Then it checks the data type of the slot so it can populate
     * 3. Then it transforms the slotStringValue to the proper datatype (e.g numeric, string or date)
     * @param chatbotSession
     * @param chatbotDescriptor
     */
    private void setDataSlotSession(ChatbotSession chatbotSession, ChatbotDescriptor chatbotDescriptor, List<SlotDataEntry> slotDataEntries) throws ChatbotException {
        Map<String, Object> slotMap = chatbotSession.getDataSlots();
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
                    slotMap.put(slotName, Boolean.valueOf(slotStringValue));
                    break;
                case NUMERIC:
                    slotMap.put(slotName, Double.valueOf(slotStringValue));
                    break;
                default:
                    slotMap.put(slotName, slotStringValue);
                    break;
            }
            slotsUpdated = true;
        };

        if (slotsUpdated) {
            this.chatbotSessionService.updateDataSlotsOnly(chatbotSession.getId(), slotMap);
        }

    }

    private List<MessageContent> processTargetAiAssistantNode(ChatNode targetChatNode, ChatbotDescriptor chatbotDescriptor, String userInput, ChatbotSession chatbotSession) throws ChatbotException {
        OpenAiAssistantDescriptor aiAssistantDescriptor =  assistantService.getByName(targetChatNode.getAiAssistantName(), chatbotDescriptor.getId(), false);

        String llmResponse = sendRequestToTheProperLLMSystem(targetChatNode, chatbotDescriptor, aiAssistantDescriptor.getOpenaiId(), userInput, chatbotSession );//     "User says: "+ userInput +" \n llm ID: "+ llmId +" \n Chatgpt Response goes here";

        List<MessageContent> messageContents = new LinkedList<>();

        MessageContent messageContent = new MessageContent();
        messageContent.setText(llmResponse);

        //TODO: DOUBLE CHECK IF THIS LINE WAS REALLY NEEDED. //List<NodeTransition> outboundTransitions = findOutboundTransitions(targetChatNode, chatbotDescriptor);
        messageContent.getButtons().addAll(buildButtonsList(chatbotSession, targetChatNode, chatbotDescriptor));

        if (targetChatNode.getAiAssistantName() != null) {
            String aiAssistantOpenaiId = aiAssistantDescriptor.getOpenaiId();
            messageContent.getButtons().add(buildAiAssistantNodeButton(aiAssistantOpenaiId));
        }

        messageContents.add(messageContent);
        return messageContents;
    }

    /**
     * Profiles values should always be separated by commas (,), this function checks if the utterance has any profile values
     * that maches the profile from the session.
     * @param profileUtterance the list of profiles separated by commas (,) listed in an utterance
     * @param profileSession the list of profiles set in the session separated by commas (,)
     * @return true, if a profile match is found, false otherwise
     */
    private boolean profileMatch(String profileUtterance, String profileSession) {
        if (!hasValue(profileUtterance))
            return true;
        if (!hasValue(profileSession))
            return false;
        Set<String> profileUtteranceSet = Arrays.stream(profileUtterance.split("\\|"))
                .collect(Collectors.toSet());
        String[] profileSessionList = profileSession.split("\\|");

        for (String sessionProfile : profileSessionList) {
            if (profileUtteranceSet.contains(sessionProfile)) {
                return true;
            }
        }
        return false;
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
            if (!profileMatch(utterance.getProfile(), chatbotSession.getProfile())) {
                continue;
            }
            messageContent.setText(getUtteranceTextBasedOnLanguageSlotSelection(utterance, languageCode));

            //add image if needed
            if (hasValue(utterance.getMediaName())) {
                String languageParam = hasValue(languageCode) ? "?language=" + languageCode : "";
                messageContent.setImage("/media/" + chatbotDescriptor.getId() + "/" + utterance.getMediaName() + languageParam);
            }


            if (targetChatNode.isAiAssistantNode()) {
                OpenAiAssistantDescriptor openAiAssistantDescriptor = assistantService.getByName(targetChatNode.getAiAssistantName(), chatbotDescriptor.getId(), false);
                messageContent.getButtons().add( buildAiAssistantNodeButton( openAiAssistantDescriptor.getOpenaiId()) );
            }

            messageContents.add(messageContent);
        }

        ChatNode passThroughTargetChatnode = this.findQualiflyingPassThroughOutboundTransition(targetChatNode, chatbotDescriptor);
        if (passThroughTargetChatnode!=null) {
            messageContents.addAll( this.processTargetNode(passThroughTargetChatnode, chatbotDescriptor, chatbotSession) );
        } else {
            List<MessageButton> messageButtons = buildButtonsList(chatbotSession, targetChatNode, chatbotDescriptor);

            //if chatbot session is set to show the mapped options we add them here
            this.addOfferOfMappedTransitionsIfNeeded(messageContents, chatbotSession, targetChatNode, messageButtons);

            //attach buttons to the last utterance
            if (messageContents != null && !messageContents.isEmpty()) {
                MessageContent lastMessageContent = messageContents.get(messageContents.size() - 1);
                lastMessageContent.getButtons().addAll(messageButtons);
            } else {
                MessageContent messageContent = new MessageContent();
                messageContent.setText("");
                messageContent.getButtons().addAll(messageButtons);
                messageContents.add(messageContent);
            }
        }


        //now before we send the message back, we replace the utterances in curly brackets by its respective slot value
        processMessageContentsSlots(messageContents, chatbotSession);

        return messageContents;
    }

    private String getMessageFromMap(Map<String, String> map, String languageCode) {
        if (languageCode == null || languageCode.isEmpty())
            languageCode = "en";

        return map.get(languageCode) != null ? map.get(languageCode) : map.get("en");

    }

    public void addOfferOfMappedTransitionsIfNeeded(List<MessageContent> messageContents, ChatbotSession chatbotSession, ChatNode chatNode, List<MessageButton> messageButtons) {
        if (messageContents == null)
            return;

        if (!chatbotSession.getOfferMappedTransitionsInputUtterance())
            return;
        if (chatNode.isFinishNode())
            return;
        MessageContent messageContent = new MessageContent();
        int i=1;
        StringBuilder sb = new StringBuilder();

        String defaultMessage = this.getMessageFromMap(this.defaultMessageForMappedButtonsMap, getLanguageCodeFromSession(chatbotSession));

        sb.append(defaultMessage);
        sb.append("<br>");
        for(MessageButton messageButton : messageButtons) {
            String optionTitle = messageButton.getTitle();
            if ("FREE_TEXT_ENTRY".equalsIgnoreCase(optionTitle))
                continue;
            sb.append(i);
            sb.append(" - ");
            sb.append(messageButton.getTitle());
            sb.append("<br>");
            i++;
        }
        messageContent.setText(sb.toString());
        messageContents.add(messageContent);
    }

    /**
     * Finds a qualifying pass-through outbound transition from the given chat node.
     *
     * @param chatNode          The chat node to search for pass-through outbound transitions.
     * @param chatbotDescriptor The chatbot descriptor.
     * @return The chat node that the qualifying pass-through transition leads to, or null if not found.
     */
    private ChatNode findQualiflyingPassThroughOutboundTransition(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor) {
        List<NodeTransition> outboundTransitions = this.findOutboundTransitions(chatNode, chatbotDescriptor);

        if (outboundTransitions != null &&
                outboundTransitions.size() == 1 &&
                outboundTransitions.get(0).isPassThroughTransition()) {
            return findChatNodeById(outboundTransitions.get(0).getTargetId(), chatbotDescriptor);
        }
        return null;
    }

    private void processMessageContentsSlots(List<MessageContent> messageContents, ChatbotSession chatbotSession) {

        for (MessageContent messageContent : messageContents) {
            if (messageContent.getText() != null)
                messageContent.setText( replaceStringWithSlotValue(messageContent.getText(), chatbotSession) );
        }
    }

    private String replaceStringWithSlotValue(String inputString, ChatbotSession chatbotSession) {
        if (inputString == null || inputString.isBlank())
            return "";
        Matcher matcher = slotPattern.matcher(inputString);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String placeholder = matcher.group(1);
            String replacement = "";
            if (chatbotSession.getDataSlots().get(placeholder) instanceof Boolean)
            {
                replacement = Boolean.toString( (Boolean) chatbotSession.getDataSlots().get(placeholder) );
            } else if (chatbotSession.getDataSlots().get(placeholder) instanceof Date) {
                //need to test this.
                replacement =  chatbotSession.getDataSlots().get(placeholder).toString();
            } else {
                replacement = (String) chatbotSession.getDataSlots().get(placeholder);
            }

            if (replacement != null) {
                matcher.appendReplacement(result, replacement);
            }
        }
        matcher.appendTail(result);
        return result.toString();
    }


    private String sendRequestToTheProperLLMSystem(ChatNode chatNode, ChatbotDescriptor descriptor, String assistantId, String userText, ChatbotSession chatbotSession) {
        String llmResponse = "";

        String openAiApiKey = chatbotSession.getChatbot().getOpenAiApiKey();

        //create a thread for the messages
        OpenAiThread openAiThread = getExistingOrCreateIfNeededOpenAiThread(chatbotSession);

        // TODO: check if this will bring any benefit. String conversationHistoryContext = buildConversationHistoryText(chatbotSession.getTranscript());

        try {
            //create a message for the thread
            openAiService.appendOpenAiMessageToThread(userText, openAiThread.getId(), openAiApiKey);
            String additionalInstructions="";
            if (chatNode.getAdditionalInstructions() != null && !chatNode.getAdditionalInstructions().isEmpty())
                additionalInstructions = replaceStringWithSlotValue(chatNode.getAdditionalInstructions(), chatbotSession);
            llmResponse = openAiService.runThread(chatbotSession, openAiThread, chatNode.getId(), additionalInstructions, assistantId, openAiApiKey);
        } catch (Exception e) {
            logger.error("Error when running request to LLM processor", e);
            throw new RuntimeException(e);
        }

        setValueForOpenAiThreadId(openAiThread.getId(), chatbotSession, descriptor);

        return llmResponse;
    }

    private void setValueForOpenAiThreadId(String value, ChatbotSession chatbotSession, ChatbotDescriptor descriptor) {
        String slotName = "openai_thread_id";
        String slotStringValue = value;
        String currentThreadId = (String)chatbotSession.getDataSlots().get(slotName);
        if (currentThreadId != null && slotStringValue==null) {
            openAiService.deleteOpenAiThread(currentThreadId, descriptor.getOpenAiApiKey());
        }
        List<SlotDataEntry> slotDataList = new ArrayList<>();
        slotDataList.add( new SlotDataEntry(slotName, slotStringValue) );
        try {
            setDataSlotSession(chatbotSession, descriptor, slotDataList);
        } catch (ChatbotException e) {
            logger.error("error when setting the data slot with open ai thread id.", e);
            throw new RuntimeException(e);
        }
    }


    /**
     * This method checks if an existing OpenAiThread exists based on the provided chatbotSession.
     * If an OpenAiThread does not exist, it creates a new one.
     *
     * @param chatbotSession The chatbot session object.
     * @return The existing or newly created OpenAiThread.
     */
    private OpenAiThread getExistingOrCreateIfNeededOpenAiThread(ChatbotSession chatbotSession) {
        //we check if a thread already exist, if not we create one.

        //try to find an existing threadId, if one does not exist
        String apiKey = chatbotSession.getChatbot().getOpenAiApiKey();
        String threadId = (String)chatbotSession.getDataSlots().get("openai_thread_id");
        OpenAiThread openAiThread;
        if (threadId == null || threadId.isBlank()) {
            openAiThread = openAiService.createOpenAiThread(apiKey);
        } else {
            openAiThread = openAiService.getOpenAiThread(apiKey, threadId);
            if (openAiThread == null) {
                openAiThread = openAiService.createOpenAiThread(apiKey);
            }
        }
        Map<String, Object> sessionDataSlots = chatbotSession.getDataSlots();
        sessionDataSlots.put("openai_thread_id", openAiThread.getId());
        chatbotSession.setDataSlots(sessionDataSlots);

        return openAiThread;
    }


    private MessageButton buildAiAssistantNodeButton(String llmId) {
        MessageButton button = new MessageButton();
        button.setTitle("FREE_TEXT_ENTRY");
        button.setPayload("/rule-llm-" + llmId + "{\"openchattext\":\"FREE_TEXT_ENTRY\"}");
        return button;
    }

    private String getLanguageCodeFromSession(ChatbotSession chatbotSession) {
        Map<String, Object> slotMap = chatbotSession.getDataSlots();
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


    private List<MessageButton> buildButtonsList(ChatbotSession chatbotSession, ChatNode chatNode, ChatbotDescriptor chatbotDescriptor) {
        List<NodeTransition> outboundTransitions = findOutboundTransitions(chatNode, chatbotDescriptor);
        List<MessageButton> messageButtons = new LinkedList<>();
        String languageCode = getLanguageCodeFromSession(chatbotSession);

        Collections.sort(outboundTransitions, Comparator.comparing(NodeTransition::getSequence));

        outboundTransitions.forEach( nodeTransition -> {
            if (!this.profileMatch(nodeTransition.getProfile(), chatbotSession.getProfile()))
                return;

            //we don't process passThroughTransitionsHere
            if (nodeTransition.isPassThroughTransition())
                return;

            //ADD slot value on payload if any
            if (hasValue( nodeTransition.getDataSlot())) {
                nodeTransition.getDataSlotOptions().forEach( dataSlotOption -> {
                    MessageButton messageButton = new MessageButton();
                    messageButton.setTitle( getDataSlotOptionTextBasedOnLanguageSlotSelection( dataSlotOption, languageCode) );
                    messageButton.setPayload("/" + nodeTransition.getTargetId() + "{\""+ nodeTransition.getDataSlot() + "\":\""+ dataSlotOption.getValue() +"\"}");
                    messageButtons.add(messageButton);
                });
            } else {
                MessageButton messageButton = new MessageButton();
                messageButton.setTitle( getNodeTransitionTextBasedOnLanguageSlotSelection( nodeTransition, languageCode ) );
                messageButton.setPayload("/" + nodeTransition.getTargetId());
                messageButtons.add(messageButton);
            }
        });

        if (chatbotSession.getAllowMappedTransitionInput()) {
            MessageButton messageButton = new MessageButton();
            messageButton.setTitle("FREE_TEXT_ENTRY");
            messageButton.setPayload(null);
            messageButtons.add(messageButton);
        }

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
        if (messageInput == null)
            return InputMessageType.FREE_TEXT;
        if (messageInput.startsWith("/rule-llm-")) { //TODO: THIS IS GOING TO BE DECOMMISSIONED, BUT WE NEED TO REMOVE FROM THE CLIENT FIRST
            return InputMessageType.RULE_LLM_FREE_TEXT;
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
