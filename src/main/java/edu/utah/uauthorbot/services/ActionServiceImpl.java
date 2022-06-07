package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.RuleSummary;
import edu.utah.uauthorbot.model.RuleSummaryMap;
import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.actions.ActionResponse;
import edu.utah.uauthorbot.model.events.Event;
import edu.utah.uauthorbot.model.events.FollowUpEvent;
import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ActionServiceImpl implements ActionService {
    private Logger logger = LoggerFactory.getLogger(ActionServiceImpl.class);
    private String testStringSlot= "";

    @Override
    public ActionResponse runAction(ActionRequest actionRequest) {
        final RuleSummaryMap storySummaryMap = buildRulesSummaryMap(actionRequest);

        if (actionRequest.getNextAction().startsWith("action_custom_flowcheck"))
            return runActionCustomFlowcheck(actionRequest, storySummaryMap);
        else if (actionRequest.getNextAction().equals("action_custom_fallback"))
            return runActionCustomFallback(actionRequest, storySummaryMap);
        else
            return buildActionResponse();

    }

    private ActionResponse runActionCustomFlowcheck(ActionRequest actionRequest, final RuleSummaryMap storySummaryMap) {
        ActionResponse actionResponse = buildActionResponse();

//        if (true) {
//            actionResponse.getResponses().get(0).put("text", "Debug message: Running checkflow action.");
//            return actionResponse;
//        }

        final RuleSummary originStory = findOriginStory(actionRequest, storySummaryMap);
        final RuleSummary targetStory = findTargetedStory(actionRequest, storySummaryMap);

//        this.testStringSlot = this.testStringSlot.concat("AB");
//        Event eventTest = new SlotEvent("session_started_metadata", testStringSlot);
//        actionResponse.getEvents().add(eventTest);


        boolean isValidTarget = isValidTarget(originStory, targetStory, storySummaryMap);

        if (!isValidTarget) {
            Map<String, Object> responseMap = new HashMap<>();
            Event event = new FollowUpEvent(originStory.getLastAction());
            actionResponse.getResponses().get(0).put("text", "I'm sorry. That is not what I would expect at this point! I will send you the last message again.");

            actionResponse.getEvents().add(event);
            actionResponse.getResponses().add(responseMap);
        }
        return actionResponse;
    }

    private ActionResponse runActionCustomFallback(ActionRequest actionRequest, final RuleSummaryMap storySummaryMap) {
        ActionResponse actionResponse = buildActionResponse();
        final RuleSummary originStory = findOriginStory(actionRequest, storySummaryMap);
        final RuleSummary targetStory = findTargetedStory(actionRequest, storySummaryMap);

        if (originStory == null && actionRequest.getNextAction().equals("action_custom_fallback")) {
            actionResponse.getResponses().get(0).put("text", "At this point it seems we are the beginning of our conversation, you can start saying 'Hi'.");
            return actionResponse;
        }

        boolean isValidTarget = isValidTarget(originStory, targetStory, storySummaryMap);

        if (!isValidTarget) {
            Map<String, Object> responseMap = new HashMap<>();
            Event event = new FollowUpEvent(originStory.getLastAction());
            actionResponse.getResponses().get(0).put("text", "I'm sorry. That is not what I would expect at this point! I will send you the last message again.");

            actionResponse.getEvents().add(event);
            actionResponse.getResponses().add(responseMap);
        }
        return actionResponse;
    }

    private boolean isValidTarget (final RuleSummary originStory, final RuleSummary targetStory, final RuleSummaryMap storySummaryMap) {
        //this if statement checks (when orign is false ) - (e.g. the begining of the conversation) if the target story
        //has a transition node that aims at it and it is not a self transition. If so, it enforces the user to navigate
        //via de transition nodes.
        if (originStory == null && !targetStoryHasTransitionToIt(targetStory, storySummaryMap) ) {
            return true;
        }
        if (targetStory == null)
            return false;
        return originStory.getRuleTargets().stream().filter(target -> target.equals(targetStory.getIntent()) ).findAny().isPresent();
    }

    private boolean targetStoryHasTransitionToIt(final RuleSummary targetStory, final RuleSummaryMap storySummaryMap) {
        return storySummaryMap.entrySet()
                .stream()
                .filter( storySummaryEntry ->
                        storySummaryEntry.getValue().getRuleTargets().contains(targetStory) &&
                        !storySummaryEntry.getValue().getIntent().equals(targetStory.getIntent()) ).findAny().isPresent();
    }


    /***
     * This method searches the previous story on the tracker, the previous story can be found by:
     * 1. Looking at the last bot event on the tracker, then looking at the metadata of the message where we can find a utter
     * 2. with the utter, we look at the storySummaryMap and see what Story has that utter
     * 3. return the story
     * @param actionRequest
     * @param storySummaryMap
     * @return
     */
    private RuleSummary findOriginStory(ActionRequest actionRequest, RuleSummaryMap storySummaryMap) {
        try {
            int numberOfEvents = BeanUtils.getArrayProperty(actionRequest, "tracker.events").length;
            String lastUserAction = null;
            for (int i=numberOfEvents; i>=0; i--) {
                int eventIndex = i -1;
                if (BeanUtils.getNestedProperty(actionRequest, "tracker.events["+eventIndex+"].event").equals("bot") ) {
                    lastUserAction = BeanUtils.getNestedProperty(actionRequest, "tracker.events["+eventIndex+"].metadata.utter_action");
                    if (lastUserAction == null)
                        break;
                    if (lastUserAction.startsWith("/"))
                        lastUserAction = lastUserAction.substring(1);
                    break;
                }
            }

            if (lastUserAction == null)
                return null;

            final String finalLastUserAction = lastUserAction;
            //now with the last user action, go through the storySummayMap and find what story it belongs
            RuleSummary ruleSummary = storySummaryMap.entrySet()
                    .stream()
                    .filter( storySummaryEntry -> finalLastUserAction.equals( storySummaryEntry.getValue().getLastAction() ))
                    .findFirst()
                    .get()
                    .getValue();
            return ruleSummary;
        } catch (Exception ex) {
            logger.error("problem reading action request. ", ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }

    /***
     * The intended story is found by the last user event on the property parse_data, intent
     * @param actionRequest
     * @param storySummaryMap
     * @return
     */
    private RuleSummary findTargetedStory(ActionRequest actionRequest, RuleSummaryMap storySummaryMap) {
        try {
            int numberOfEvents = BeanUtils.getArrayProperty(actionRequest, "tracker.events").length;
            String targetIntent = null;
            for (int i=numberOfEvents; i>=0; i--) {
                int eventIndex = i -1;
                if (BeanUtils.getNestedProperty(actionRequest, "tracker.events["+eventIndex+"].event").equals("user") ) {
                    targetIntent = BeanUtils.getNestedProperty(actionRequest, "tracker.events["+eventIndex+"].parse_data.intent.name");
                    break;
                }
            }

            if (targetIntent == null)
                return null;

            final String finalTargetIntent = targetIntent;
            //now with the last user action, go through the storySummayMap and find what story it belongs
            RuleSummary ruleSummary = storySummaryMap.entrySet()
                    .stream()
                    .filter( storySummaryEntry -> finalTargetIntent.equals( storySummaryEntry.getValue().getIntent() ))
                    .findFirst()
                    .get()
                    .getValue();
            return ruleSummary;
        } catch (Exception ex) {
            logger.error("problem reading action request. ", ex.getMessage());
            ex.printStackTrace();
        }
        return null;

    }



    private RuleSummaryMap buildRulesSummaryMap(ActionRequest actionRequest) {
        RuleSummaryMap storySummaryMap = new RuleSummaryMap();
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
            storySummaryMap.put(ruleSummary.getIntent(), ruleSummary);
        }
        ;

        return storySummaryMap;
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
