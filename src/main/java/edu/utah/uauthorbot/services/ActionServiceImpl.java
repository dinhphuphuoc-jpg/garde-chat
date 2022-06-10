package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.enums.ActionsEnum;
import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.model.Chatbot;
import edu.utah.uauthorbot.model.ChatbotSession;
import edu.utah.uauthorbot.model.RuleSummary;
import edu.utah.uauthorbot.model.RuleSummaryMap;
import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.actions.ActionResponse;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.events.Event;
import edu.utah.uauthorbot.model.events.FollowUpEvent;
import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ActionServiceImpl implements ActionService {
    @Autowired
    private ChatbotSessionService chatbotSessionService;

    @Autowired
    private ChatbotService chatbotService;

    @Autowired
    private Serialization serialization;


    private Logger logger = LoggerFactory.getLogger(this.getClass());

    /***
     * A chatbot session with ID demo will always allow the bot to run and execute it, however nothing will be persisted on the database.
     * To run any incoming action we do the following.
     * 1. If action is action_start. A chatbot session is started, granted the session exists
     * 2. If action is action_finish. A chatbot session is finished
     * 3. If the action is anything else, we check is the chatbot session is "started" if so continue, if not a error message is sent back to the user
     *
     *
     * @param actionRequest
     * @return
     */
    @Override
    public ActionResponse runAction(ActionRequest actionRequest) {
        //before running any action. check if the chatsession is valid. , allow to run only if it is a valid chat session, or the chat session id is "demo"


        ChatbotSession chatbotSession;

        if (actionRequest.getSenderId().equals("demo")) {
            chatbotSession = chatbotSessionService.getById(actionRequest.getSenderId());
            if (chatbotSession == null) {
                chatbotSession = this.createDemoChatbotSession();
            }
        } else {
            chatbotSession = chatbotSessionService.getById(actionRequest.getSenderId());
        }
        if (!actionRequest.getSenderId().equalsIgnoreCase("demo") && chatbotSession == null) {
            return this.followUpAction("This chat session does not exist.", ActionsEnum.GOODBYE);
        }


        try {
            // Step 1
            if (actionRequest.getNextAction().equals("action_start")) {
                if (actionRequest.getSenderId().equals("demo")) {
                    chatbotSession = this.createDemoChatbotSession();
                }
                this.chatbotSessionService.startSession(chatbotSession.getId());
                return this.buildActionResponse(); //return an empty response
            }

            //Step 2
            if (actionRequest.getNextAction().equals("action_finish")) {
                this.chatbotSessionService.finishSession(chatbotSession.getId());
                //TODO: MAKE A CALL TO FLOWABLE SERVICE ABOUT THE FINISHING OF THE CHATBOT SESSION HERE
                return this.buildActionResponse(); //return an empty response
            }

            //step 3
            //update data session and slots
            this.updateDataSession(actionRequest, chatbotSession);
        } catch (ChatbotException ex) {
            return this.followUpAction(ex.getMessage(), ActionsEnum.GOODBYE);
        }



        final RuleSummaryMap ruleSummaryMap = buildRulesSummaryMap(actionRequest);


        //here we decide which action to run

        if (actionRequest.getNextAction().startsWith("action_custom_flowcheck"))
            return runActionCustomFlowcheck(actionRequest, ruleSummaryMap);
        else if (actionRequest.getNextAction().equals("action_custom_fallback"))
            return runActionCustomFallback(actionRequest, ruleSummaryMap);


        return buildActionResponse();
    }


    private ChatbotSession createDemoChatbotSession () {

        //for the demo we don't care about witch one to pick, we just pick one.
        Chatbot chatbot = this.chatbotService.getChatbots().iterator().next();
        ChatbotSession chatbotSession = new ChatbotSession();
        chatbotSession.setId("demo");
        chatbotSession.setChatbot(chatbot);
        try {
            this.chatbotSessionService.deleteSession("demo");
            this.chatbotSessionService.createSession(chatbotSession);
        } catch (ChatbotException e) {
            e.printStackTrace();
        }
        return chatbotSession;
    }


    private void updateDataSession(ActionRequest actionRequest, ChatbotSession chatbotSession) throws ChatbotException {
        if (chatbotSession == null)
            return;

        if (chatbotSession.getStatus() != ChatbotSessionStatus.STARTED) {
            throw new ChatbotException("Chatbot session hasn't started or it has already finished");
        }

        String serializedSlots = serialization.serializeDataSlots(actionRequest.getTracker().getSlots());
        try {
            this.chatbotSessionService.updateSession(actionRequest.getSenderId(), "", serializedSlots);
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


//            int numberOfEvents = BeanUtils.getArrayProperty(actionRequest, "tracker.events").length;
//            String lastUserAction = null;
//            for (int i=numberOfEvents; i>=0; i--) {
//                int eventIndex = i -1;
//                if (BeanUtils.getNestedProperty(actionRequest, "tracker.events["+eventIndex+"].event").equals("bot") ) {
//                    lastUserAction = BeanUtils.getNestedProperty(actionRequest, "tracker.events["+eventIndex+"].metadata.utter_action");
//                    if (lastUserAction == null)
//                        break;
//                    if (lastUserAction.startsWith("/"))
//                        lastUserAction = lastUserAction.substring(1);
//                    break;
//                }
//            }
//
//            if (lastUserAction == null)
//                return null;
//
//            final String finalLastUserAction = lastUserAction;
//            //now with the last user action, go through the ruleSummayMap and find what rule it belongs
//            RuleSummary ruleSummary = ruleSummaryMap.entrySet()
//                    .stream()
//                    .filter( ruleSummaryEntry -> finalLastUserAction.equals( ruleSummaryEntry.getValue().getLastAction() ))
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
