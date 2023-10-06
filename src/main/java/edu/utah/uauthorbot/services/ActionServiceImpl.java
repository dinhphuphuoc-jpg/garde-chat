package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.enums.ActionsEnum;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.*;
import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.actions.ActionResponse;
import edu.utah.uauthorbot.model.descriptors.ChatbotLargeLanguageModelDescriptor;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.model.enums.DataType;
import edu.utah.uauthorbot.model.events.Event;
import edu.utah.uauthorbot.model.events.FollowUpEvent;
import edu.utah.uauthorbot.model.events.SlotEvent;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionChunk;
import edu.utah.uauthorbot.model.openai.chatgpt.ChatCompletionRequest;
import edu.utah.uauthorbot.model.openai.chatgpt.CompletionMessage;
//import edu.utah.uauthorbot.model.openai.langchain.LocalCompletionRequest;
import edu.utah.uauthorbot.services.chatgpt.CompletionService;
import edu.utah.uauthorbot.services.langchainserver.LangchainServerService;
import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.util.*;

@Service
public class ActionServiceImpl implements ActionService {
    @Autowired
    private ChatbotSessionService chatbotSessionService;

    @Autowired
    private TranscriptService conversationTranscriptService;

    @Autowired
    private CallbackService callbackService;

    @Autowired
    private SftpService sftpService;

    @Autowired
    private Serialization serialization;

    @Autowired
    private CompletionService completionService;
    @Autowired
    private LangchainServerService langchainServerService;

    @Autowired
    private ChatbotLargeLanguageModelService chatbotLargeLanguageModelService;


    private Logger logger = LoggerFactory.getLogger(this.getClass());

    private static ChatbotSession mockedSession;

//    private ChatbotSession getMockedSession() {
//        try {
//            if (mockedSession == null)
//                mockedSession = chatbotSessionService.createAnonymousSession(131L, null, null, false, new HashMap<>());
//        } catch (ChatbotException ex) {
//            return null;
//        }
//        return mockedSession;
//
//    }

    /***
     * To run any incoming action we do the following.
     * 1. If action is action_start. A chatbot session is started, granted the session exists
     * 2. If action is action_finish. A chatbot session is finished
     * 3. If the action is anything else, we check is the chatbot session is "started" if so continue, if not a error message is sent back to the user
     *
     * @param actionRequest
     * @return
     */
    @Override
    public ActionResponse runAction(ActionRequest actionRequest) {
        //before running any action. check if the chatsession is valid. , allow to run only if it is a valid chat session, or the chat session id is "demo"
        ChatbotSession chatbotSession;

        chatbotSession = chatbotSessionService.getById(actionRequest.getSenderId());
//        chatbotSession  = getMockedSession();

        if (chatbotSession == null) {
            return this.followUpAction("This chat session does not exist.", ActionsEnum.GOODBYE);
        }
        chatbotSession.setDataSlots(serialization.deserializeFromJson(chatbotSession.getDataSlotsJson(), chatbotSession.getDataSlots().getClass() ));// .deserializeDataSlots(chatbotSession.getDataSlotsJson()));
        if (actionRequest.getNextAction().equals("action_validate_slot_mappings"))
            return runActionValidateSlotMappings(actionRequest, null); //this is where we convert the slots from string to boolean and numeric if necessary.
        try {
            // Step 1
            if (actionRequest.getNextAction().equals("action_start")) {
                ActionResponse actionResponse = this.buildActionResponse();
                this.chatbotSessionService.startSession(chatbotSession.getId());
                //set the slots with initial data on the response
                chatbotSession.getDataSlots().entrySet().forEach( dataSlotEntry -> {
                    actionResponse.getEvents().add(new SlotEvent(dataSlotEntry.getKey(), dataSlotEntry.getValue()));
                });
                return actionResponse;
            }

            //Step 2
            if (actionRequest.getNextAction().equals("action_finish")) {
                this.chatbotSessionService.finishSession(chatbotSession.getId(), ChatbotSessionStatusReason.FINISHED_BY_USER);
                //Add to  callback queue
                callbackService.addToCallbackQueue(chatbotSession.getId());
                sftpService.addToSftpQueue(chatbotSession.getId());
                ActionResponse actionResponse = this.buildActionResponse();
                actionResponse.getResponses().get(0).put("text", "/end_chat");//send a signal to the client that the chatbot session is finished.
                return actionResponse;
            }

            //update data session and slots
            if (actionRequest.getNextAction().equals("action_story_end")) {
                this.updateDataSession(actionRequest, chatbotSession);
                return this.buildActionResponse(); //return an empty response
            }
        } catch (ChatbotException ex) {
            return this.followUpAction(ex.getMessage(), ActionsEnum.GOODBYE);
        }

        final RuleSummaryMap ruleSummaryMap = buildRulesSummaryMap(actionRequest);
        //here we decide which action to run
        if (actionRequest.getNextAction().startsWith("action_custom_flowcheck"))
            return runActionCustomFlowcheck(actionRequest, ruleSummaryMap);
        else if (actionRequest.getNextAction().startsWith("action_setslot_")) {
            ActionResponse actionResponse = runActionSetSlot(actionRequest, chatbotSession);
            return actionResponse;
        }
        else if (actionRequest.getNextAction().startsWith("action_llm_")) {
            ActionResponse actionResponse = runActionLlm(actionRequest, chatbotSession, ruleSummaryMap);
            return actionResponse;
        }
        else if (actionRequest.getNextAction().equals("action_custom_fallback"))
            return runActionCustomFallback(actionRequest, ruleSummaryMap);
//        else if () { here is where we can create an action so can invoke chatgpt for a general
        //conversation.
//
//        }


        return buildActionResponse();
    }


    private void updateDataSession(ActionRequest actionRequest, ChatbotSession chatbotSession) throws ChatbotException {
        if (chatbotSession == null)
            return;

        if (chatbotSession.getStatus() != ChatbotSessionStatus.IN_PROGRESS) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SESSION_HAS_NOT_STARTED_OR_ALREADY_FINISHED);
        }

        Transcript transcript = conversationTranscriptService.generateTranscript(actionRequest);

        String serializedSlots = serialization.serializePojo(actionRequest.getTracker().getSlots());
        String serializedTranscript = serialization.serializePojo(transcript);
        try {
            this.chatbotSessionService.updateSession(actionRequest.getSenderId(), serializedTranscript, serializedSlots);
        } catch (ChatbotException ex) {
            logger.error("Unable to persist slots on the database. Error message: " + ex.getMessage());
            throw ex;
        }
    }

    private ActionResponse followUpAction(String message, ActionsEnum action) {
        return followUpActionBuilder(message, action.getUtterance());
    }

    private ActionResponse followUpActionBuilder(String message, String action) {
        Map<String, Object> responseMap = new HashMap<>();
        ActionResponse actionResponse = buildActionResponse();
        Event event = new FollowUpEvent(action);
        actionResponse.getResponses().get(0).put("text", message);
        actionResponse.getEvents().add(event);
        actionResponse.getResponses().add(responseMap);
        return actionResponse;
    }

    private ActionResponse runActionCustomFlowcheck(ActionRequest actionRequest, final RuleSummaryMap ruleSummaryMap) {


//        if (true) {
//            actionResponse.getResponses().get(0).put("text", "Debug message: Running checkflow action.");
//            return actionResponse;
//        }

        final RuleSummary originRule = findOriginRule(actionRequest, ruleSummaryMap);
        final RuleSummary targetRule = findTargetedRule(actionRequest, ruleSummaryMap);

//        this.testStringSlot = this.testStringSlot.concat("AB");
//        Event eventTest = new SlotEvent("session_started_metadata", testStringSlot);
//        actionResponse.getEvents().add(eventTest);


        boolean isValidTarget = isValidTarget(originRule, targetRule, ruleSummaryMap);

        if (!isValidTarget) {
            return followUpActionBuilder("I'm sorry. That is not what I would expect at this point! I will send you the last message again.", originRule.getLastAction());
        }

        return  buildActionResponse();
    }

    private ActionResponse runActionLlm (final ActionRequest actionRequest, ChatbotSession chatbotSession, final RuleSummaryMap ruleSummaryMap) {
        ActionResponse actionResponse = buildActionResponse();
        final RuleSummary originRule = findOriginRuleFromLLMAction(actionRequest.getNextAction(), ruleSummaryMap);

        String userInput = (String)actionRequest.getTracker().getSlots().get("openchattext");
        String llmId = originRule.getIntent().substring(9); //"rule-llm-5454545454"

        ChatbotLargeLanguageModelDescriptor descriptor = chatbotLargeLanguageModelService.getById(llmId, chatbotSession.getChatbot().getId());


        //run a call to chatgpt as the parameters say
        String llmResponse = sendRequestToTheProperLLMSystem( descriptor, userInput, chatbotSession );//     "User says: "+ userInput +" \n llm ID: "+ llmId +" \n Chatgpt Response goes here";
        actionResponse.getResponses().get(0).put("text", llmResponse);


        //find in the domain the response, so we can use the same response on this response (minus the text)
        ArrayList buttonsArray = this.getArrayOfButtonsFromLastUtteranceReference(actionRequest);

        actionResponse.getResponses().get(0).put("buttons", buttonsArray) ;

        return actionResponse;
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
            completionMessage.setRole( role );
            completionMessage.setContent(conversationEntry.getContent().getText());
            completionMessages.add(completionMessage);
        }
//        transcript.getEntries().get(0)
        return completionMessages;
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


    private ArrayList getArrayOfButtonsFromLastUtteranceReference (ActionRequest actionRequest) {
        ArrayList finalArrayList = new ArrayList();
        try {
            LinkedHashMap domainHashMap = (LinkedHashMap) actionRequest.getDomain();
            LinkedHashMap responsesHashMap = (LinkedHashMap) domainHashMap.get("responses");
            ArrayList<LinkedHashMap> utteranceArrayListMap = (ArrayList<LinkedHashMap>) responsesHashMap.get(actionRequest.getTracker().getSlots().get("llm_utterance_reference"));
            LinkedHashMap linkedHashMap = utteranceArrayListMap.get(0);
            finalArrayList = (ArrayList) linkedHashMap.get("buttons");
        } catch (Exception ex) {
            logger.error("Error at retrieving utterance reference.", ex);
        }
        return finalArrayList;
    }


    private RuleSummary findOriginRuleFromLLMAction(final String actionName, final RuleSummaryMap ruleSummaryMap) {

        for (String key : ruleSummaryMap.keySet() ) {
            RuleSummary ruleSummary = ruleSummaryMap.get(key);
            if (ruleSummary.getActions().stream().filter( action -> action.equals(actionName) ).findFirst().isPresent() ) {
                return ruleSummary;
            }
        }
        return null;
    }

    private ActionResponse runActionSetSlot(final ActionRequest actionRequest, ChatbotSession chatbotSession) {
        ActionResponse actionResponse = buildActionResponse();
        String codedSlots = actionRequest.getNextAction().substring(15);
        String decodedSlots = new String(Base64.getDecoder().decode( codedSlots ));

        Object[] objects = serialization.deserializeArray(decodedSlots);
        try {
            for (Object o : objects) {
                Map<String, String> oMap = (Map<String, String>) o;
                String slotName = BeanUtils.getProperty(o, "name");
                String slotValue = BeanUtils.getProperty(o, "value");

                DataType dataType = this.getSlotDataType(actionRequest, slotName);
                SlotEvent slotEvent;
                switch (dataType) {
                    case BOOLEAN:
                        slotEvent = new SlotEvent(slotName, Boolean.valueOf(slotValue));
                        break;
                    case NUMERIC:
                        slotEvent = new SlotEvent(slotName, Double.valueOf(slotValue));
                        break;
                    default:
                        slotEvent = new SlotEvent(slotName, slotValue);
                        break;
                }
                actionResponse.getEvents().add(slotEvent);
            }
            this.updateDataSlotsOnSession(chatbotSession, actionRequest, objects);
        } catch (IllegalAccessException e) {
            logger.error("Error finding slot data.", e.getMessage());
            return null;
        } catch (InvocationTargetException e) {
            logger.error("Error finding slot data.", e.getMessage());
            return null;
        } catch (NoSuchMethodException e) {
            logger.error("Error finding slot data.", e.getMessage());
            return null;
        } catch (ChatbotException e) {
            logger.error("Error updateing data slots on database.", e.getMessage());
        }
        return actionResponse;
    }

    private void updateDataSlotsOnSession(ChatbotSession chatbotSession, ActionRequest actionRequest, Object[] dataSlots) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException, ChatbotException {

        for (Object o : dataSlots) {
            String slotName = BeanUtils.getProperty(o, "name");
            String slotValue = BeanUtils.getProperty(o, "value");

            DataType dataType = this.getSlotDataType(actionRequest, slotName);
            switch (dataType) {
                case BOOLEAN:
                    chatbotSession.getDataSlots().put(slotName, Boolean.valueOf(slotValue));
                    break;
                case NUMERIC:
                    chatbotSession.getDataSlots().put(slotName, Double.valueOf(slotValue));
                    break;
                default:
                    chatbotSession.getDataSlots().put(slotName, slotValue);
                    break;
            }

        }
        this.chatbotSessionService.updateDataSlotsOnly(chatbotSession.getId(), this.serialization.serializePojo(chatbotSession.getDataSlots()));

    }


    private ActionResponse runActionCustomFallback(ActionRequest actionRequest, final RuleSummaryMap ruleSummaryMap) {
        ActionResponse actionResponse = buildActionResponse();
        final RuleSummary originRule = findOriginRule(actionRequest, ruleSummaryMap);
        final RuleSummary targetRule = findTargetedRule(actionRequest, ruleSummaryMap);

        if (originRule == null && actionRequest.getNextAction().equals("action_custom_fallback")) {
            actionResponse.getResponses().get(0).put("text", "At this point it seems we are the beginning of our conversation, you can start saying 'Hi'.");
            return actionResponse;
        }

        boolean isValidTarget = isValidTarget(originRule, targetRule, ruleSummaryMap);

        if (!isValidTarget) {
            Map<String, Object> responseMap = new HashMap<>();
            Event event = new FollowUpEvent(originRule.getLastAction());
            actionResponse.getResponses().get(0).put("text", "I'm sorry. That is not what I would expect at this point! I will send you the last message again.");

            actionResponse.getEvents().add(event);
            actionResponse.getResponses().add(responseMap);
        }
        return actionResponse;
    }


    private ActionResponse runActionValidateSlotMappings(ActionRequest actionRequest, final RuleSummaryMap ruleSummaryMap) {
        ActionResponse actionResponse = buildActionResponse();
        actionRequest.getTracker().getSlots().forEach( (slotName, slotValue) -> {
            DataType dataType = this.getSlotDataType(actionRequest, slotName);
            switch (dataType) {
                case BOOLEAN:
                    if (slotValue instanceof String) {
                        SlotEvent slotEvent = new SlotEvent(slotName, Boolean.valueOf((String) slotValue));
                        actionResponse.getEvents().add(slotEvent);
                    }
                    break;
                case NUMERIC:
                    if (slotValue instanceof String) {
                        String slotValueString = (String) slotValue;
                        if ( !(slotValueString.isBlank() || slotValueString.isEmpty())) {
                            SlotEvent slotEvent = new SlotEvent(slotName, Double.valueOf(slotValueString));
                            actionResponse.getEvents().add(slotEvent);
                        }
                    }
                    break;
                default:
                    break;
            }
        }) ;

        return actionResponse;
    }


    private DataType getSlotDataType(ActionRequest actionRequest, String slotName) {
        DataType dataType = null;
        if (slotName.equals("session_started_metadata")) {
            return DataType.TEXT;
        }
        try {
            String dataTypeString = BeanUtils.getNestedProperty(actionRequest.getDomain(), "slots."+slotName+".type");
            if (dataTypeString.equals("bool"))
                dataType = DataType.BOOLEAN;
            else if (dataTypeString.equals("float"))
                dataType = DataType.NUMERIC;
            else
                dataType = DataType.TEXT;

        } catch (IllegalAccessException e) {
            logger.error("Error finding slot data type for slot name '" + slotName +"'.", e.getMessage());
            return null;
        } catch (InvocationTargetException e) {
            logger.error("Error finding slot data type for slot name '" + slotName +"'.", e.getMessage());
            return null;
        } catch (NoSuchMethodException e) {
            logger.error("Error finding slot data type for slot name '" + slotName +"'.", e.getMessage());
            return null;
        }
        return dataType;
    }


    private boolean isValidTarget (final RuleSummary originRule, final RuleSummary targetRule, final RuleSummaryMap ruleSummaryMap) {
        //this if statement checks (when orign is false ) - (e.g. the beginning of the conversation) if the target rule
        //has a transition node that aims at it and it is not a self transition. If so, it enforces the user to navigate
        //via de transition nodes.
        if (originRule == null && !targetRuleHasTransitionToIt(targetRule, ruleSummaryMap) ) {
            return true;
        }
        if (targetRule == null)
            return false;
        return originRule.getRuleTargets().stream().filter(target -> target.equals(targetRule.getIntent()) ).findAny().isPresent();
    }

    private boolean targetRuleHasTransitionToIt(final RuleSummary targetRule, final RuleSummaryMap ruleSummaryMap) {
        return ruleSummaryMap.entrySet()
                .stream()
                .filter( ruleSummaryEntry ->
                        ruleSummaryEntry.getValue().getRuleTargets().contains(targetRule) &&
                        !ruleSummaryEntry.getValue().getIntent().equals(targetRule.getIntent()) ).findAny().isPresent();
    }


    /***
     * This method searches the previous rule on the tracker, the previous rule can be found by:
     * 1. Looking at the last bot event on the tracker, then looking at the metadata of the message where we can find a utter
     * 2. with the utter, we look at the ruleSummaryMap and see what rule has that utter
     * 3. return the rule
     * @param actionRequest
     * @param ruleSummaryMap
     * @return
     */
    private RuleSummary findOriginRule(ActionRequest actionRequest, RuleSummaryMap ruleSummaryMap) {
        try {

            int lastIndexBotEvent = this.findLastIndexOfEvent("bot", actionRequest);
            int lastIndexStartSession = this.findLastIndexOfEvent("session_started", actionRequest);
            if (lastIndexStartSession > lastIndexBotEvent) {
                return null;
            }

            //we need the utterance to identify the intent where it came from
            String lastUtterance = BeanUtils.getNestedProperty(actionRequest, "tracker.events["+lastIndexBotEvent+"].metadata.utter_action");
            return findRuleSummaryByUtterance(lastUtterance, ruleSummaryMap);
        } catch (Exception ex) {
            logger.error("problem reading action request. ", ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }

    private RuleSummary findRuleSummaryByUtterance(String utterance, RuleSummaryMap ruleSummaryMap) {
        Optional<Map.Entry<String, RuleSummary>> ruleSummaryEntryOptional = ruleSummaryMap.entrySet().stream()
                .filter( entry ->  entry.getValue().getLastAction().equals(utterance) )
                .findFirst();
        if (ruleSummaryEntryOptional.isPresent()) {
            return ruleSummaryEntryOptional.get().getValue();
        }
        return null;
    }


    private int findLastIndexOfEvent(String eventName, ActionRequest actionRequest) {
        int lastIndexFound = -1;
        try {
            int numberOfEvents = BeanUtils.getArrayProperty(actionRequest, "tracker.events").length;
            String lastUserAction = null;
            for (int i = numberOfEvents; i >= 0; i--) {
                int eventIndex = i - 1;
                if (BeanUtils.getNestedProperty(actionRequest, "tracker.events[" + eventIndex + "].event").equals(eventName)) {
                    lastIndexFound = eventIndex;
                    break;
                }
            }
        } catch (Exception ex) {
            logger.error("problem reading action request. ", ex.getMessage());
            ex.printStackTrace();
        }
        return lastIndexFound;
    }

    /***
     * The intended rule is found by the last user event on the property parse_data, intent
     * @param actionRequest
     * @param ruleSummaryMap
     * @return
     */
    private RuleSummary findTargetedRule(ActionRequest actionRequest, RuleSummaryMap ruleSummaryMap) {
        try {
            String latestIntent = BeanUtils.getNestedProperty(actionRequest, "tracker.latestMessage.intent.name");
            return ruleSummaryMap.get(latestIntent);

//
//            int numberOfEvents = BeanUtils.getArrayProperty(actionRequest, "tracker.events").length;
//            String targetIntent = null;
//            for (int i=numberOfEvents; i>=0; i--) {
//                int eventIndex = i -1;
//                if (BeanUtils.getNestedProperty(actionRequest, "tracker.events["+eventIndex+"].event").equals("user") ) {
//                    targetIntent = BeanUtils.getNestedProperty(actionRequest, "tracker.events["+eventIndex+"].parse_data.intent.name");
//                    break;
//                }
//            }
//
//            if (targetIntent == null)
//                return null;
//
//            final String finalTargetIntent = targetIntent;
//            //now with the last user action, go through the ruleSummayMap and find what rule it belongs
//            RuleSummary ruleSummary = ruleSummaryMap.entrySet()
//                    .stream()
//                    .filter( ruleSummaryEntry -> finalTargetIntent.equals( ruleSummaryEntry.getValue().getIntent() ))
//                    .findFirst()
//                    .get()
//                    .getValue();
//            return ruleSummary;
        } catch (Exception ex) {
            logger.error("problem reading action request. ", ex.getMessage());
            ex.printStackTrace();
        }
        return null;

    }



    private RuleSummaryMap buildRulesSummaryMap(ActionRequest actionRequest) {
        RuleSummaryMap ruleSummaryMap = new RuleSummaryMap();
        Object objRules = ((LinkedHashMap<String, Object>) actionRequest.getDomain()).get("rules");
        Object objResponses = ((LinkedHashMap<String, Object>) actionRequest.getDomain()).get("responses");
        ArrayList<LinkedHashMap<String, Object>> rulesList = (ArrayList<LinkedHashMap<String, Object>>) objRules;
        LinkedHashMap<String, Object> responsesList = (LinkedHashMap<String, Object>) objResponses;

        if (rulesList == null)
            return ruleSummaryMap;
        for (Object objRule : rulesList) {
            LinkedHashMap<String, Object> ruleMap = (LinkedHashMap<String, Object>) objRule;

            String ruleName = (String) ruleMap.get("rule");
            ArrayList<LinkedHashMap<String, String>> ruleSteps = (ArrayList<LinkedHashMap<String, String>>) ruleMap.get("steps");

            RuleSummary ruleSummary = new RuleSummary();
            ruleSummary.setIntent(ruleName);

            for (int i = 0; i < ruleSteps.size(); i++) {
                LinkedHashMap<String, String> stepMap = ruleSteps.get(i);
                if (stepMap.containsKey("action")) {
                    String actionName = stepMap.get("action");
                    ruleSummary.getActions().add(actionName);
                    ruleSummary.setLastAction(actionName);
                }
            }

            /*Now we populate the target based on the buttons of the last action, if any. */
            if (responsesList.containsKey(ruleSummary.getLastAction())) {
                ArrayList<Object> response = (ArrayList<Object>) responsesList.get(ruleSummary.getLastAction());
                if (response.size() > 0) {
                    LinkedHashMap<String, Object> responseMap = (LinkedHashMap<String, Object>) response.get(0);
                    if (responseMap.containsKey("buttons")) {
                        ArrayList<LinkedHashMap<String, String>> buttonsArrayList = (ArrayList<LinkedHashMap<String, String>>) responseMap.get("buttons");
                        for (LinkedHashMap<String, String> buttonMap : buttonsArrayList) {
                            int indexFirstCurlyBracket = buttonMap.get("payload").indexOf("{");
                            if (indexFirstCurlyBracket != -1 )
                                ruleSummary.getRuleTargets().add(buttonMap.get("payload").substring(1, indexFirstCurlyBracket)); //we do this to preveting getting the slash
                            else
                                ruleSummary.getRuleTargets().add(buttonMap.get("payload").substring(1)); //we do this to preveting getting the slash

                        }
                    }
                }
            }
            ruleSummaryMap.put(ruleSummary.getIntent(), ruleSummary);
        }
        ;

        return ruleSummaryMap;
    }


    private ActionResponse buildActionResponse() {
        ActionResponse actionResponse = new ActionResponse();
        Map<String, Object> responseMap = new HashMap<>();
//        Event event = new FollowUpEvent("utter_goodbye");
        responseMap.put("text", null);
        responseMap.put("buttons", new ArrayList<>());
        responseMap.put("elements", new ArrayList<>());
        responseMap.put("custom", null);
        responseMap.put("template", null);
        responseMap.put("response", null);
        responseMap.put("image", null);
        responseMap.put("attachment", null);

//        actionResponse.getEvents().add(event);
        actionResponse.getResponses().add(responseMap);
        return actionResponse;
    }

    private String findPreviousIntent(ActionRequest actionRequest) {
        return "";
    }

    private String findLastBotUtterance(ActionRequest actionRequest) {
//        ArrayList<LinkedHashMap<String, Object>> events =  (ArrayList<LinkedHashMap<String, Object>>)actionRequest.getTracker().get("events");
//
//        ArrayList<LinkedHashMap<String, Object>> botEvents = events.stream().filter( evt-> evt.get("event").equals("bot")).collect(Collectors.toList());
        return "";

    }

    private boolean checkIfCurrentIntentIsTargetFromPreviousIntent(String currentIntent, String previousIntent, ActionRequest actionRequest) {
        return false;
    }

}
