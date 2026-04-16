package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.model.descriptors.AiAssistantDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotMediaDescriptor;
import edu.utah.uauthorbot.model.descriptors.EntityDetectionRequestDescriptor;
import edu.utah.uauthorbot.model.entities.AiAssistant;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.model.enums.DataSlotSettingType;
import edu.utah.uauthorbot.model.enums.InputMessageType;
import edu.utah.uauthorbot.repository.AiAssistantRepository;
import edu.utah.uauthorbot.services.llm.LlmConversationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ConversationService {
    private final DescriptorService descriptorService;
    private final ChatbotSessionService chatbotSessionService;
    private final ChatbotMediaService chatbotMediaService;
    private final CallbackService callbackService;
    private final LlmConversationService llmConversationService;
    private final DataSlotUtilsService dataSlotUtilsService;

    private final SftpService sftpService;
    private final TranscriptService transcriptService;
    private final AssistantService assistantService;
    private final Serialization serialization;
    private final BooleanExpressionEvaluatorService booleanExpressionEvaluatorService;
    private final AiAssistantRepository aiAssistantRepository;


    @Value("#{${uauthorbot.default-message-for-mapped-buttons-map}}")
    private Map<String, String> defaultMessageForMappedButtonsMap;

    @Value("#{${uauthorbot.default-message-prefix-for-mapped-buttons-map-with-ai}}")
    private Map<String, String> defaultMessageForPrefixWithAI;

    @Value("#{${uauthorbot.default-message-fill-requested-data}}")
    private Map<String, String> defaultMessageFillRequestedData;



    @Value("#{${uauthorbot.default-message-for-invalid-option-map}}")
    private Map<String, String> defaultMessageForInvalidOptionMap;

    @Value("#{${uauthorbot.default-message-for-disabled_assistant-map}}")
    private Map<String, String> defaultMessageForDisabledAssistantMap;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public ConversationService(
            DescriptorService descriptorService,
            ChatbotSessionService chatbotSessionService,
            ChatbotMediaService chatbotMediaService,
            CallbackService callbackService,
            LlmConversationService llmConversationService,
            DataSlotUtilsService dataSlotUtilsService,
            SftpService sftpService,
            TranscriptService transcriptService,
            AssistantService assistantService,
            Serialization serialization, BooleanExpressionEvaluatorService booleanExpressionEvaluatorService, AiAssistantRepository aiAssistantRepository) {
        this.descriptorService = descriptorService;
        this.chatbotSessionService = chatbotSessionService;
        this.chatbotMediaService = chatbotMediaService;
        this.callbackService = callbackService;
        this.llmConversationService = llmConversationService;
        this.dataSlotUtilsService = dataSlotUtilsService;
        this.sftpService = sftpService;
        this.transcriptService = transcriptService;
        this.assistantService = assistantService;
        this.serialization = serialization;
        this.booleanExpressionEvaluatorService = booleanExpressionEvaluatorService;
        this.aiAssistantRepository = aiAssistantRepository;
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
    public ChatbotMessage processConversation(String payloadInput, String messageLabel, ChatbotSession chatbotSession, List<Map<String, Object>> dataSlots) throws ChatbotException {

        ChatbotMessage chatbotMessage = new ChatbotMessage();
        //PRE-process

        this.chatbotSessionService.startSessionIfNeeded(chatbotSession.getId());

        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbotSession.getChatbot());
        ChatNode lastChatNode = findLastChatNode(chatbotDescriptor, chatbotSession);
        InputMessageType messageType = identifyInputType(payloadInput);


        String targetNodeId = null;
        ChatNode targetChatNode = null;
        boolean processFreeText = false;

        //checks if target node is an initial node
        if (lastChatNode == null) {
            if (!this.isValidInitialNode(getNodeIdFromPayload(payloadInput), chatbotDescriptor, messageType)) {
                MessageContent messageContent = new MessageContent("/end_chat");
                messageContent.setText("Initial chatnode (initial intent) not defined.");
                chatbotMessage.getMessageContentList().add(messageContent);
                return chatbotMessage;
            }
        }

        switch (messageType) {
            case TARGET_NODE:
                targetNodeId = getNodeIdFromPayload(payloadInput);
                if (dataSlots != null && !dataSlots.isEmpty()) {
                    setDataSlotSession(chatbotSession, chatbotDescriptor, buildSlotDataEntry(dataSlots));
                }

                targetChatNode = findChatNodeById(targetNodeId, chatbotDescriptor);
                break;
            case FREE_TEXT:
                processFreeText = true;
                targetChatNode = lastChatNode;
                break;
            default:
                break;
        }

        //now let's process the target node
        if (processFreeText || targetChatNode == null) {
            if (targetChatNode == null) {
                targetChatNode = lastChatNode;
            }


            //is transition unique and configured to collect slot?
            NodeTransition transitionCollectingDataSlot = findTransitionCollectingDataSlot(targetChatNode, chatbotDescriptor);
            if (transitionCollectingDataSlot != null && transitionCollectingDataSlot.getDataSlot() != null && (transitionCollectingDataSlot.getDataSlotSettingType() == null || transitionCollectingDataSlot.getDataSlotSettingType() == DataSlotSettingType.LLM)) {
                targetChatNode = processDataSlotSettingTransition(transitionCollectingDataSlot, payloadInput, chatbotDescriptor, chatbotSession, chatbotMessage);
                //check if all the dataslots contain values, if not stay on the same node.
                if (!allDataSlotsContainValue(chatbotSession, transitionCollectingDataSlot.getDataSlot())) {
                    String message = this.getMessageFromMap(this.defaultMessageFillRequestedData, getLanguageCodeFromSession(chatbotSession));
                    chatbotMessage.getMessageContentList().add(new MessageContent(message));
                    targetChatNode = lastChatNode;
                    targetChatNode = getTargetNodeAfterDecisionNodeIfApplicable(targetChatNode, chatbotDescriptor, chatbotSession);
                    processTargetNode(lastChatNode, chatbotDescriptor, chatbotSession, chatbotMessage);
                } else {

                    targetChatNode = getTargetNodeAfterDecisionNodeIfApplicable(targetChatNode, chatbotDescriptor, chatbotSession);
                    processTargetNode(targetChatNode, chatbotDescriptor, chatbotSession, chatbotMessage);
                }
            } else {
                targetChatNode = getTargetNodeAfterDecisionNodeIfApplicable(targetChatNode, chatbotDescriptor, chatbotSession);
                targetChatNode = this.processFreeTextEntry(targetChatNode, payloadInput, chatbotDescriptor, chatbotSession, chatbotMessage);
            }
        } else {
            targetChatNode = getTargetNodeAfterDecisionNodeIfApplicable(targetChatNode, chatbotDescriptor, chatbotSession);
            processTargetNode(targetChatNode, chatbotDescriptor, chatbotSession, chatbotMessage);
        }

        //find the final target node, in case the node is a passthrough node
        ChatNode finalTargetNode = findTargetNodeAfterPassThroughTransitions(targetChatNode, chatbotDescriptor);

        //persist to conversation history
        transcriptService.appendConversationToTranscript(chatbotSession, payloadInput, messageLabel, chatbotMessage, finalTargetNode);

        this.addToCallbackQueueIfNeeded(targetChatNode, chatbotSession);

        //check if we need to close the session.
        this.closeChatbotSessionIfNeeded(chatbotSession, targetChatNode, chatbotMessage);
        return chatbotMessage;
    }

    /**
     * Determines and retrieves the target chat node after processing a decision node, if applicable.
     * If the specified chat node is a decision node, this method processes it and returns the resulting
     * target chat node. If the result is non-null, the target node is returned; otherwise, the original
     * chat node is returned.
     *
     * @param chatNode the current chat node to be evaluated and potentially processed
     * @param chatbotDescriptor the configuration and descriptor of the chatbot
     * @param chatbotSession the session context of the currently active chatbot conversation
     * @return the target chat node after processing a decision node if applicable; otherwise, the original chat node
     * @throws ChatbotException if an error occurs during the decision node processing
     */
    private ChatNode getTargetNodeAfterDecisionNodeIfApplicable(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor, ChatbotSession chatbotSession) throws ChatbotException {
        if (chatNode != null && chatNode.isDecisionNode()) {
            ChatNode targetChatnodeAfterDecisionNode = processDecisionNode(chatNode, chatbotDescriptor, chatbotSession);
            if (targetChatnodeAfterDecisionNode != null) {
                chatNode = targetChatnodeAfterDecisionNode;
            }
        }
        return chatNode;
    }

    private List<ParamEntry> buildSlotDataEntry(List<Map<String, Object>> dataList) {
        List<ParamEntry> slotDataEntryList = new ArrayList<>();
        dataList.forEach(data -> {
            String slotName = (String) data.get("dataSlotName");
            String slotValue = (String) data.get("dataSlotValue");
            slotDataEntryList.add(new ParamEntry(slotName, slotValue));
        });
        return slotDataEntryList;
    }

    private List<ParamEntry> buildSlotDataEntryFromMessageButton(MessageButton messageButton) {
        List<ParamEntry> slotDataEntryList = new ArrayList<>();
        List<DataSlotOptionPayload> dataList = messageButton.getDataSlotOptionPayloadList();
        dataList.forEach(data -> {
            String slotName = data.getDataSlotName();
            String slotValue = data.getDataSlotValue();
            slotDataEntryList.add(new ParamEntry(slotName, slotValue));
        });
        return slotDataEntryList;
    }


    private boolean allDataSlotsContainValue(ChatbotSession chatbotSession, String dataSlotNamesCommaSeparated) {
        if (dataSlotNamesCommaSeparated == null)
            return true;
        String[]  dataSlotNames = dataSlotNamesCommaSeparated.split(",");
        for (String dataSlotName : dataSlotNames) {
            if (chatbotSession.getDataSlots().get(dataSlotName) == null || "".equals(chatbotSession.getDataSlots().get(dataSlotName))) {
                return false;
            }
        }
        return true;
    }

    private ChatNode processDataSlotSettingTransition(NodeTransition nodeTransition, String payloadInput, ChatbotDescriptor chatbotDescriptor, ChatbotSession chatbotSession, ChatbotMessage chatbotMessage) throws ChatbotException {

        List<DataSlot> dataSlotList = new ArrayList<>();
        List<String> dataSlotNames = List.of( nodeTransition.getDataSlot().split(",") );

        dataSlotNames.forEach(slotName -> {
            DataSlot dataSlot = chatbotDescriptor.getProperties().getDataSlots().stream().filter( ds -> slotName.equals(ds.getName()) ).findFirst().orElse(null);
            if (dataSlot == null) {
                logger.error("Unable to find data slot with name: " + slotName);
                return;
            }
            dataSlotList.add(dataSlot);
        });


        EntityDetectionRequestDescriptor entityDetectionRequestDescriptor = new EntityDetectionRequestDescriptor();
        entityDetectionRequestDescriptor.setDataDictionary( dataSlotList );
        entityDetectionRequestDescriptor.setText(payloadInput);
        entityDetectionRequestDescriptor.setLlmConfigName(nodeTransition.getLlmModelDataSlot());
        Map<String , Object> data = llmConversationService.detectDataFromString(entityDetectionRequestDescriptor, chatbotDescriptor);

        if (data == null || data.isEmpty()) {
            ChatNode targetChatNode = findChatNodeById(nodeTransition.getSourceId(), chatbotDescriptor);
            return targetChatNode;
        }

        List<ParamEntry> slotDataEntryList = new ArrayList<>();
        data.forEach((key, value) -> {
            Object slotValue = data.get(key);
            ParamEntry slotDataEntry = new ParamEntry(key, slotValue.toString());
            slotDataEntryList.add(slotDataEntry);
        });
        setDataSlotSession(chatbotSession, chatbotDescriptor, slotDataEntryList);
        ChatNode targetChatNode = findChatNodeById(nodeTransition.getTargetId(), chatbotDescriptor);
        return targetChatNode;

    }

    //this function checks if the transition is set to collect data slot
    private NodeTransition findTransitionCollectingDataSlot(ChatNode sourceChatNode, ChatbotDescriptor chatbotDescriptor) {
        List<NodeTransition> nodeTransitionList = this.findOutboundTransitions(sourceChatNode, chatbotDescriptor);
        if (nodeTransitionList == null || nodeTransitionList.size() != 1) return null;
        if (nodeTransitionList.get(0).getDataSlot() == null) return null;
        return nodeTransitionList.get(0);
    }


    private void addToCallbackQueueIfNeeded(ChatNode chatNode, ChatbotSession chatbotSession) {
        if (chatNode == null)
            return;
        if (!chatNode.isCallbackTriggerNode())
            return;
        callbackService.addToCallbackQueue(chatbotSession.getId(), chatNode.getTriggerNodeDelay());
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

    private Map<String, List<String>> getListOfCandidateTransitions(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor, String languageCode) {
        List<NodeTransition> transitionNodes = findOutboundTransitions(chatNode, chatbotDescriptor);

        Map<String, List<String>> candidateTransitions = new HashMap<>();
        transitionNodes.stream().forEach(transitionNode -> {
            if (transitionNode.isPassThroughTransition()) return;
            String chatnodeId = transitionNode.getTargetId();
            String transitionLabel = getLabelNodeTransitionBasedOnLanguageCode(transitionNode, languageCode).trim();
            if (transitionLabel.isEmpty() || transitionLabel.isBlank()) return;
            List<String> transitionStrings = new ArrayList<>();
            transitionStrings.add(transitionLabel);

            ChatNode targetNode = findChatNodeById(chatnodeId, chatbotDescriptor);
            targetNode.getMatchingExamples().stream().forEach(example -> {
                transitionStrings.add(example);
            });
            candidateTransitions.put(chatnodeId, transitionStrings);
        });
//        candidateTransitions.put("InvalidOption", List.of("Unrecognized Option"));
        return candidateTransitions;
    }

    /**
     * Retrieves the label for a node transition based on the specified language code.
     * If an alternate label for the specified language code is available, it returns that label.
     * Otherwise, it defaults to returning the transition's default text label.
     *
     * @param nodeTransition the node transition object containing label information and alternate language entries
     * @param languageCode the language code used to determine the desired label (e.g., "en", "fr")
     * @return the label associated with the specified language code, or the default label if no match is found
     */
    private String getLabelNodeTransitionBasedOnLanguageCode(NodeTransition nodeTransition, String languageCode) {
        String defaultLabel = nodeTransition.getText();
        if (nodeTransition.getAlternateLanguageLabelArray() == null || languageCode == null || nodeTransition.getAlternateLanguageLabelArray().isEmpty() )
            return defaultLabel;

        AlternateLanguageEntry alternateLanguage = nodeTransition.getAlternateLanguageLabelArray().stream().filter( alternateLanguageEntry -> languageCode.equalsIgnoreCase(alternateLanguageEntry.getCode())).findFirst().orElse(null);
        if (alternateLanguage == null)
            return defaultLabel;

        return alternateLanguage.getValue();
    }

    private ChatNode processFreeTextEntry(ChatNode chatNode, String payload, ChatbotDescriptor chatbotDescriptor, ChatbotSession chatbotSession, ChatbotMessage chatbotMessage) throws ChatbotException {
        boolean allowMappedTransitionInput = chatbotSession.getAllowMappedTransitionInput() == null ? false : chatbotSession.getAllowMappedTransitionInput();

        String chatnodeClassifiedByLLM = null;
        boolean isNumericInputAndAllowMappedTransitionInput = isStringAnInteger(payload) && allowMappedTransitionInput;
        if (!isNumericInputAndAllowMappedTransitionInput) {
            NodeTransition transitionCollectingDataSlot = this.findTransitionCollectingDataSlot(chatNode, chatbotDescriptor);
            if (transitionCollectingDataSlot == null || (transitionCollectingDataSlot.getDataSlotSettingType() == DataSlotSettingType.LLM || transitionCollectingDataSlot.getDataSlotSettingType() == null)) {
                Map<String, List<String>> candidateTransitions = getListOfCandidateTransitions(chatNode, chatbotDescriptor, getLanguageCodeFromSession(chatbotSession));
                chatnodeClassifiedByLLM = llmConversationService.classifyUserTextInput(payload, candidateTransitions);
            }
        }

        if (chatnodeClassifiedByLLM != null) {
            ChatNode targetChatNode = findChatNodeById(chatnodeClassifiedByLLM, chatbotDescriptor);
            if (targetChatNode != null)
                processTargetNode(targetChatNode, chatbotDescriptor, chatbotSession, chatbotMessage);
            else
                processInvalidTargetNode(chatNode, chatbotSession, chatbotDescriptor, chatbotMessage);
            return targetChatNode;

        } else if ( isNumericInputAndAllowMappedTransitionInput) {
            //now we want to assess what free text is. can the free text be mapped to a target node.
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
                if (mappedMessageButton.getDataSlotOptionPayloadList() != null && !mappedMessageButton.getDataSlotOptionPayloadList().isEmpty()) {
                    setDataSlotSession(chatbotSession, chatbotDescriptor, buildSlotDataEntryFromMessageButton(mappedMessageButton));
                }
                ChatNode targetChatNode = findChatNodeById(targetNodeId, chatbotDescriptor);
                if (targetChatNode != null)
                    processTargetNode(targetChatNode, chatbotDescriptor, chatbotSession, chatbotMessage);
                else
                    processInvalidTargetNode(chatNode, chatbotSession, chatbotDescriptor, chatbotMessage);
                return targetChatNode;
            } else {
                processInvalidTargetNode(chatNode, chatbotSession, chatbotDescriptor, chatbotMessage);
            }

        } else if ( chatNode.isAiAssistantNode() ) { //let's process the AI node
            processTargetAiAssistantNode(chatNode, chatbotDescriptor, payload, chatbotSession, chatbotMessage );
        } else {
            processInvalidTargetNode(chatNode, chatbotSession, chatbotDescriptor, chatbotMessage);
        }

        //if chatbot session is set to show the mapped options we add them here
        List<MessageButton> messageButtons = buildButtonsList(chatbotSession, chatNode, chatbotDescriptor);
        this.addOfferOfMappedTransitionsIfNeeded(chatbotMessage, chatbotSession, chatNode, messageButtons);
        return chatNode;
    }

    private void closeChatbotSessionIfNeeded(ChatbotSession chatbotSession, ChatNode chatNode, ChatbotMessage chatbotMessage) throws ChatbotException {
        if (chatNode == null || !chatNode.isFinishNode())
            return;
        callbackService.addToCallbackQueue(chatbotSession.getId(), 0);
        sftpService.addToSftpQueue(chatbotSession.getId());
        MessageContent messageContent = new MessageContent("/end_chat");
        chatbotMessage.getMessageContentList().add(messageContent);
        this.chatbotSessionService.finishSession(chatbotSession.getId(), ChatbotSessionStatusReason.FINISHED_BY_USER);
    }


    private void processInvalidTargetNode(ChatNode lastChatNode, ChatbotSession chatbotSession, ChatbotDescriptor chatbotDescriptor, ChatbotMessage chatbotMessage) {

        MessageContent errorMessageContent = new MessageContent();
        String errorMessage = this.getMessageFromMap(this.defaultMessageForInvalidOptionMap, getLanguageCodeFromSession(chatbotSession));
        errorMessageContent.setText(errorMessage + "<br>");
        chatbotMessage.getMessageContentList().add(errorMessageContent);

        List<MessageButton> messageButtons = buildButtonsList(chatbotSession, lastChatNode, chatbotDescriptor);

        markChatbotMessageAllowFreeTextIfNecessary(chatbotMessage, lastChatNode, chatbotSession, chatbotDescriptor);

        chatbotMessage.setButtons(messageButtons);

    }

    private void markChatbotMessageAllowFreeTextIfNecessary(ChatbotMessage chatbotMessage, ChatNode chatNode, ChatbotSession chatbotSession, ChatbotDescriptor chatbotDescriptor) {
        boolean isSingleTransitionSlotSettingByDetection = this.chatNodeHasSingleTransitionToSetSlotViaTextDetection(chatNode, chatbotDescriptor);
        if (chatNode.isAiAssistantNode() || isSingleTransitionSlotSettingByDetection || chatbotSession.getAllowMappedTransitionInput()) {
            chatbotMessage.setAllowFreeText(true);
        }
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
    private void setDataSlotSession(ChatbotSession chatbotSession, ChatbotDescriptor chatbotDescriptor, List<ParamEntry> slotDataEntries) throws ChatbotException {
        Map<String, Object> slotMap = chatbotSession.getDataSlots();
        boolean slotsUpdated = false;
        boolean redcapRecordUpdated = false;
        for(ParamEntry slotDataEntry : slotDataEntries) {
            String slotName = slotDataEntry.getName();
            if (slotName.startsWith("redcap_"))
                redcapRecordUpdated = true;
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
                    try {
                        slotMap.put(slotName, Double.valueOf(slotStringValue));
                    } catch (NumberFormatException nfe) {
                        slotMap.put(slotName, null);
                    }
                    break;
                default:
                    slotMap.put(slotName, slotStringValue);
                    break;
            }
            slotsUpdated = true;
        };

        if (slotsUpdated) {
            this.chatbotSessionService.updateDataSlotsOnly(chatbotSession.getId(), slotMap, redcapRecordUpdated);
        }

    }

    private void processTargetAiAssistantNode(ChatNode targetChatNode, ChatbotDescriptor chatbotDescriptor, String userInput, ChatbotSession chatbotSession, ChatbotMessage chatbotMessage) throws ChatbotException {
        AiAssistantDescriptor aiAssistantDescriptor =  assistantService.getByName(targetChatNode.getAiAssistantName(), chatbotDescriptor.getId(), false);

        LlmResponse llmResponse = sendRequestToTheProperLLMSystem(targetChatNode, chatbotDescriptor, aiAssistantDescriptor.getId(), userInput, chatbotSession );//     "User says: "+ userInput +" \n llm ID: "+ llmId +" \n Chatgpt Response goes here";

        MessageContent messageContent = new MessageContent();
        messageContent.setText(llmResponse.getResponse());
        messageContent.setLlmMetadata(llmResponse);

        //TODO: DOUBLE CHECK IF THIS LINE WAS REALLY NEEDED. //List<NodeTransition> outboundTransitions = findOutboundTransitions(targetChatNode, chatbotDescriptor);
        chatbotMessage.getButtons().addAll(buildButtonsList(chatbotSession, targetChatNode, chatbotDescriptor));

        if (targetChatNode.getAiAssistantName() != null) {
            chatbotMessage.setAllowFreeText(true);
        }

        chatbotMessage.getMessageContentList().add(messageContent);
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

    private ChatbotMediaDescriptor findMediaByName(final List<ChatbotMediaDescriptor> mediaDescriptors, final String name) {
        return mediaDescriptors.stream().filter(media -> media.getName().equals(name)).findFirst().orElse(null);
    }

    private void processTargetNode(ChatNode targetChatNode, ChatbotDescriptor chatbotDescriptor, ChatbotSession chatbotSession, ChatbotMessage chatbotMessage) throws ChatbotException {
        //set the slots that are defined in the target node.
        this.setDataSlotSession(chatbotSession, chatbotDescriptor, targetChatNode.getSlotDataEntries());
        String languageCode = getLanguageCodeFromSession(chatbotSession);

        List<ChatbotMediaDescriptor> mediaDescriptors = chatbotMediaService.getAll(chatbotDescriptor.getId());

        Iterator<Utterance> iterator = targetChatNode.getUtterances().stream().iterator();
        while (iterator.hasNext()) {
            Utterance utterance = iterator.next();
            if (!profileMatch(utterance.getProfile(), chatbotSession.getProfile())) {
                continue;
            }

            if (utterance.getUserPause()) {
                MessageContentPause messageContentPause = new MessageContentPause();
                messageContentPause.setPauseText( getUtteranceTextBasedOnLanguageSlotSelection(utterance, languageCode));
                chatbotMessage.getMessageContentList().add(messageContentPause);
                continue;
            }

            MessageContent messageContent = new MessageContent();
            messageContent.setText(getUtteranceTextBasedOnLanguageSlotSelection(utterance, languageCode));

            //add image if needed
            if (hasValue(utterance.getMediaName())) {
                String languageParam = hasValue(languageCode) ? "?language=" + languageCode : "";

                ChatbotMediaDescriptor mediaDescriptor = this.findMediaByName(mediaDescriptors, utterance.getMediaName());

                if (mediaDescriptor != null) {
                    switch (mediaDescriptor.getMediaType()) {
                        case IMAGE:
                            messageContent.setImage("/media/" + chatbotDescriptor.getId() + "/" + utterance.getMediaName() + languageParam);
                            break;
                        case YOUTUBE_VIDEO:
                            YoutubeVideo youtubeVideo = serialization.deserializeFromObject(mediaDescriptor.getMediaContent().getDefaultContent(), YoutubeVideo.class);
                            messageContent.setYoutubeVideo(youtubeVideo);
                            break;
                        default:
                            break;
                    }
                }
            }

            chatbotMessage.getMessageContentList().add(messageContent);
        }

        ChatNode passThroughTargetChatnode = this.findQualiflyingPassThroughOutboundTransition(targetChatNode, chatbotDescriptor);
        if (passThroughTargetChatnode!=null) {
            this.processTargetNode(passThroughTargetChatnode, chatbotDescriptor, chatbotSession, chatbotMessage);
        } else {
            List<MessageButton> messageButtons = buildButtonsList(chatbotSession, targetChatNode, chatbotDescriptor);

            //if chatbot session is set to show the mapped options we add them here
            this.addOfferOfMappedTransitionsIfNeeded(chatbotMessage, chatbotSession, targetChatNode, messageButtons);

            //attach buttons to the last utterance
            chatbotMessage.setButtons(messageButtons);
        }

        this.markChatbotMessageAllowFreeTextIfNecessary(chatbotMessage, targetChatNode, chatbotSession, chatbotDescriptor);


        //now before we send the message back, we replace the utterances in curly brackets by its respective slot value
        processMessageContentsSlots(chatbotMessage, chatbotSession);
    }


    /**
     * Processes a decision node by evaluating its outbound transitions and determining the next chat node to navigate to.
     * Only pass-through transitions with true-evaluated conditions are considered.
     *
     * @param decisionNode The current decision node being processed.
     * @param chatbotDescriptor The chatbot descriptor containing the structure and configuration of the chatbot.
     * @param chatbotSession The current session data for the chatbot interaction.
     * @return The next chat node in the flow based on the evaluated conditions, or null if no valid transition is found.
     */
    private ChatNode processDecisionNode(ChatNode decisionNode, ChatbotDescriptor chatbotDescriptor, ChatbotSession chatbotSession) throws ChatbotException {
        List<NodeTransition> outboundTransitions = findOutboundTransitions(decisionNode, chatbotDescriptor);
        ChatNode returnNode = null;
        Collections.sort(outboundTransitions, Comparator.comparing(NodeTransition::getSequence));

        for (NodeTransition outboundTransition : outboundTransitions) {
            if (!outboundTransition.isPassThroughTransition())
                continue;
            Boolean expressionResult = false;
            if (outboundTransition.getConditionExpression() == null || outboundTransition.getConditionExpression().isEmpty()) {
                expressionResult = true;
            }
            else {
                Map<String, Object> dataSlotsCopy = new HashMap<>(chatbotSession.getDataSlots());
                dataSlotsCopy.put("PROFILE", chatbotSession.getProfile());
                expressionResult = booleanExpressionEvaluatorService.evaluate(outboundTransition.getConditionExpression(), dataSlotsCopy);
            }

            if (expressionResult) {
                returnNode = findChatNodeById(outboundTransition.getTargetId(), chatbotDescriptor);
                break;
            }
        }
        if (returnNode == null) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DECISION_NODE_DID_NOT_EVALUATE_TRUE_EXPRESSION);
        }
        return returnNode;
    }

    /**
     * Retrieves a message from the provided map based on the given language code.
     * If the language code is null or empty, it defaults to "en".
     * If the map does not contain a message for the specified language code,
     * it attempts to return the message for the "en" key.
     *
     * @param map a mapping of language codes to corresponding messages
     * @param languageCode the language code for which the message is to be retrieved
     * @return the message corresponding to the given language code or the default
     *         "en" message if the specified language code is not found in the map
     */
    private String getMessageFromMap(Map<String, String> map, String languageCode) {
        if (languageCode == null || languageCode.isEmpty())
            languageCode = "en";

        return map.get(languageCode) != null ? map.get(languageCode) : map.get("en");

    }

    public void addOfferOfMappedTransitionsIfNeeded(ChatbotMessage chatbotMessage, ChatbotSession chatbotSession, ChatNode chatNode, List<MessageButton> messageButtons) {
        if (chatbotMessage.getMessageContentList().isEmpty())
            return;

        if (!chatbotSession.getOfferMappedTransitionsInputUtterance())
            return;
        if (chatNode.isFinishNode())
            return;
        if (messageButtons == null || messageButtons.isEmpty())
            return;
        chatbotMessage.setAllowFreeText(true);
        MessageContent messageContent = new MessageContent();
        int i=1;
        StringBuilder sb = new StringBuilder();


        final String languageCode = getLanguageCodeFromSession(chatbotSession);
        String defaultMessage = this.getMessageFromMap(this.defaultMessageForMappedButtonsMap, languageCode);
        if (chatNode.isAiAssistantNode()) {
            defaultMessage = this.getMessageFromMap(this.defaultMessageForPrefixWithAI, languageCode) + defaultMessage;
        }


        sb.append(defaultMessage);
        sb.append("<br>");
        for(MessageButton messageButton : messageButtons) {
            sb.append(i);
            sb.append(" - ");
            sb.append(messageButton.getTitle());
            sb.append("<br>");
            i++;
        }
        messageContent.setText(sb.toString());
        chatbotMessage.getMessageContentList().add(messageContent);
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

    //find the target node after going through passthrough transitions
    private ChatNode findTargetNodeAfterPassThroughTransitions(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor) {
        ChatNode finalChatNode = chatNode;
        ChatNode nextChatNode = findQualiflyingPassThroughOutboundTransition(chatNode, chatbotDescriptor);
        if (nextChatNode == null) {
            return finalChatNode;
        }
        return findTargetNodeAfterPassThroughTransitions(nextChatNode, chatbotDescriptor);
    }

    private void processMessageContentsSlots(ChatbotMessage chatbotMessage, ChatbotSession chatbotSession) {

        for (IMessageContent imessageContent : chatbotMessage.getMessageContentList()) {
            if (!(imessageContent instanceof MessageContent)) {
                continue;
            }
            MessageContent messageContent = (MessageContent) imessageContent;
            if (messageContent.getText() != null)
                messageContent.setText(dataSlotUtilsService.replaceStringWithSlotValue(messageContent.getText(), chatbotSession) );
        }
    }

    private LlmResponse sendRequestToTheProperLLMSystem(ChatNode chatNode, ChatbotDescriptor descriptor, String assistantId, String userText, ChatbotSession chatbotSession) {
        LlmResponse llmResponse;


        // TODO: check if this will bring any benefit. String conversationHistoryContext = buildConversationHistoryText(chatbotSession.getTranscript());

        try {
            //create a message for the thread
            String additionalInstructions="";
            if (chatNode.getAdditionalInstructions() != null && !chatNode.getAdditionalInstructions().isEmpty())
                additionalInstructions = dataSlotUtilsService.replaceStringWithSlotValue(chatNode.getAdditionalInstructions(), chatbotSession);
            if (this.isAssistantEnabled(assistantId))
                llmResponse = llmConversationService.runAssistant(assistantId, descriptor, userText, additionalInstructions, chatbotSession, chatNode.isUseConversationHistory());
            else
                llmResponse = buildLlmResponseForInactiveAssistant(assistantId, getLanguageCodeFromSession(chatbotSession));
        } catch (ChatbotException cbex) {
            llmResponse = new LlmResponse();
            logger.error("Error when running request to LLM processor");
            llmResponse.setError("Error on LLM module to process message message. " + cbex.getChatbotError().getErrorMessage() );
        }
        catch (Exception e) {
            logger.error("Error when running request to LLM processor", e);
            llmResponse = new LlmResponse();
            llmResponse.setError("Error on LLM module to process message message. " + e.getMessage() );
        }

        return llmResponse;
    }

    private boolean isAssistantEnabled(String assistantId) {
        AiAssistant aiAssistant = aiAssistantRepository.findById(assistantId).orElse(null);
        if (aiAssistant == null) {return false;}
        return aiAssistant.isEnabled();
    }

    private LlmResponse buildLlmResponseForInactiveAssistant(String assistantId, String languageCode) {
        LlmResponse llmResponse = new LlmResponse();
        llmResponse.setAssistantId(assistantId);
        llmResponse.setInputTokenCount(0);
        llmResponse.setOutputTokenCount(0);
        llmResponse.setResponse(getMessageFromMap(defaultMessageForDisabledAssistantMap, languageCode));
        llmResponse.setError("The assistant you requested is not enabled. Assistant ID: " + assistantId);
        llmResponse.setResponseTimeMs(0L);
        return llmResponse;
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

    private String getButtonLabelBasedOnLanguage(NodeTransitionDataSlotOption nodeTransitionDataSlotOption, String languageCode) {
        String defaultText = nodeTransitionDataSlotOption.getLabel();
        if ( hasValue(languageCode)) {
            for (AlternateLanguageEntry alternateLanguageEntry : nodeTransitionDataSlotOption.getAlternateLanguageArray()) {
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

            if (nodeTransition.getDataSlotSettingType() == DataSlotSettingType.LLM) {
                return;
            }
            if (hasValue(nodeTransition.getDataSlot()) && nodeTransition.getDataSlotSettingType() == null) {
                return;
            }

            if (hasValue(nodeTransition.getDataSlot()) && nodeTransition.getDataSlotSettingType() == DataSlotSettingType.BUTTONS) {
                nodeTransition.getTransitionDataSlotOptions().forEach(dso -> {
                    MessageButton messageButton = new MessageButton();
                    messageButton.setTitle(getButtonLabelBasedOnLanguage(dso, languageCode));
                    messageButton.setPayload("/"+ nodeTransition.getTargetId());
                    messageButton.setDataSlotOptionPayloadList(dso.getDataSlotPayloadOptions());
                    messageButtons.add(messageButton);
                });

            } else {
                MessageButton messageButton = new MessageButton();
                messageButton.setTitle(getNodeTransitionTextBasedOnLanguageSlotSelection(nodeTransition, languageCode));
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

    private boolean chatNodeHasSingleTransitionToSetSlotViaTextDetection(ChatNode chatNode, ChatbotDescriptor chatbotDescriptor) {
        List<NodeTransition> outboundTransitions= findOutboundTransitions(chatNode, chatbotDescriptor);
        return outboundTransitions != null
                && outboundTransitions.size() == 1
                && hasValue(outboundTransitions.get(0).getDataSlot())
                && outboundTransitions.get(0).getDataSlotSettingType() != DataSlotSettingType.BUTTONS;
    }


    /**
     * This method identifies what kind of input it is. it can be node target, free text, node target with slot setting.
      * @return
     */
    private InputMessageType identifyInputType(String messageInput) {
        if (messageInput == null)
            return InputMessageType.FREE_TEXT;
        if (messageInput.startsWith("/")) {
            //for now it is just node target. we will address slot setting later
            if (inputContainSlotSettingPayload(messageInput))
                return InputMessageType.TARGET_NODE_WITH_SLOT_SETTING;
            return InputMessageType.TARGET_NODE;

        } else {
            return InputMessageType.FREE_TEXT;
        }
    }

    private boolean inputContainSlotSettingPayload(String messageInput) {
        return messageInput.indexOf("{") > 1 && messageInput.indexOf("}") > 1;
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
