package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.NodeTransition;
import edu.utah.uauthorbot.model.Utterance;
import edu.utah.uauthorbot.rasamodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RasaBuilderImpl implements RasaBuilder{

    @Value("${rasa.domain.file}")
    private String rasaDomainFile;

    @Value("${rasa.nlu.file}")
    private String rasaNluFile;

    @Value("${rasa.stories.file}")
    private String rasaStoriesFile;

    @Value("${rasa.rules.file}")
    private String rasaRulesFile;


    private Logger logger = LoggerFactory.getLogger(RasaBuilderImpl.class);

    @Override
    public void buildRasaFiles(List<ChatNode> chatNodeList, List<NodeTransition> nodeTransitionList) {
        Map<String, ChatNode> chatNodeMap = chatNodeList.stream().collect(Collectors.toMap(ChatNode::getId, Function.identity()));
        Map<String, NodeTransition> nodeTransitionMap = nodeTransitionList.stream().collect(Collectors.toMap(NodeTransition::getId, Function.identity()));

        Domain domain = generateDomain(chatNodeMap, nodeTransitionMap);
        Nlu nlu = generateNlu(chatNodeMap);
        Stories stories = generateStories(chatNodeMap, nodeTransitionMap);
        Rules rules = generateRules(chatNodeMap, nodeTransitionMap);

        //TODO: ADD THE CODE TO GENERATE AND PUT OUT THE YAML FILES
        this.saveRasaFileContent(domain);
        this.saveRasaFileContent(nlu);
        this.saveRasaFileContent(stories);
        this.saveRasaFileContent(rules);
//
//        System.out.println("domain.toYaml()");
//        System.out.println(domain.toYaml());
//        System.out.println("nlu.toYaml()");
//        System.out.println(nlu.toYaml());
//        System.out.println("stories.toYaml()");
//        System.out.println(stories.toYaml());
//        System.out.println("rules.toYaml()");
//        System.out.println(rules.toYaml());
    }

    private void saveRasaFileContent(IRasaBaseModel model) {
        try {
            String filename = "";
            if (model instanceof Domain) {
                filename = rasaDomainFile;
            } else if (model instanceof Nlu) {
                filename = rasaNluFile;
            } else if (model instanceof Stories) {
                filename = rasaStoriesFile;
            } else if (model instanceof Rules) {
                filename = rasaRulesFile;
            } else {
                return;
            }
            File file = new File(filename);
            FileOutputStream fileOutputStream = new FileOutputStream(file, false); // true to append, false to overwrite.
            byte[] myBytes = model.toYaml().getBytes();
            fileOutputStream.write(myBytes);
            fileOutputStream.close();
        } catch (FileNotFoundException ex) {
            ex.printStackTrace();
            logger.error("Unable to save domain file: " + ex.getMessage());
        } catch (IOException ex) {
            ex.printStackTrace();
            logger.error("Unable to save domain file: " + ex.getMessage());
        }
    }

    private Domain generateDomain(Map<String, ChatNode> chatNodeMap, Map<String, NodeTransition> nodeTransitionMap) {
        Domain domain = new Domain();
        domain.getIntents().add("bot_challenge");
        domain.getIntents().add("goodbye");
        for (ChatNode chatNode : chatNodeMap.values()) {
            domain.getIntents().add(chatNode.getId());
        }

        for (ChatNode chatNode : chatNodeMap.values()) {

            for (Utterance utterance : chatNode.getUtterances()) {
                String utterId = utterance.getId();
                String utterText = utterance.getUtteranceText();
                Response response = new Response();
                response.setUtter(utterId);
                response.setText(utterText);
                domain.getResponses().add(response);
            }

            //check if the node has a transition to another node, if so we create the button options.
            List<NodeTransition> outboundTransitions = getTransitions(chatNode.getId(), nodeTransitionMap);

            for (NodeTransition nodeTransition : outboundTransitions) {
                int numberOfResponses = domain.getResponses().size();
                if (numberOfResponses > 0) {
                    Response lastResponse = domain.getResponses().get(numberOfResponses-1);
                    ResponseButton responseButton = new ResponseButton();
                    responseButton.setTitle(nodeTransition.getText());
                    ChatNode targetNode = chatNodeMap.get(nodeTransition.getTargetId());
                    responseButton.setPayload("/" + targetNode.getId());
                    lastResponse.getButtons().add(responseButton);
                }
            }
        }


        /*ADD THE DEFAULT RESPONSES AS IT SEEMS RASA NEEDS THEM*/
        Response goodbyeResponse = new Response();
        goodbyeResponse.setText("Bye");
        goodbyeResponse.setUtter("utter_goodbye");

        Response iamabotResponse = new Response();
        iamabotResponse.setText("I am a bot, powered by UofU");
        iamabotResponse.setUtter("utter_iamabot");

        domain.getResponses().add(goodbyeResponse);
        domain.getResponses().add(iamabotResponse);
        return domain;
    }

    private Nlu generateNlu(Map<String, ChatNode> chatNodeMap) {
        Nlu nlu = new Nlu();

        for (ChatNode chatNode : chatNodeMap.values() ){
            if (chatNode.getMatchingExamples().size() == 0 )
                continue;
            Intent intent = new Intent();
            intent.setIntent(chatNode.getId());
            chatNode.getMatchingExamples().forEach( example -> intent.getExamples().add(example) );
            nlu.getIntents().add(intent);
        };


        Intent goodbye = new Intent();
        goodbye.setIntent("goodbye");
        goodbye.getExamples().add("good bye");
        goodbye.getExamples().add("see you later");
        goodbye.getExamples().add("good night");
        goodbye.getExamples().add("goodbye");
        goodbye.getExamples().add("have a nice day");
        goodbye.getExamples().add("see you around");
        goodbye.getExamples().add("bye bye");
        goodbye.getExamples().add("see you later");


        Intent botChallenge = new Intent();
        botChallenge.setIntent("bot_challenge");
        botChallenge.getExamples().add("are you a bot?");
        botChallenge.getExamples().add("are you a human?");
        botChallenge.getExamples().add("am I talking to a bot?");
        botChallenge.getExamples().add("am I talking to a human?");

        nlu.getIntents().add(goodbye);
        nlu.getIntents().add(botChallenge);

        return nlu;
    }

    private Stories generateStories(Map<String, ChatNode> chatNodeMap, Map<String, NodeTransition> nodeTransitionMap) {
        Stories stories = new Stories();

        for (ChatNode chatNode : chatNodeMap.values()) {
            Story story = new Story();
            story.setStory(chatNode.getId());
//			Optional<NodeTransition> transitionToChatNodeOptional = nodeTransitionMap.values().stream().filter(
//							nodeTransition -> nodeTransition.getTargetId().equals(chatNode.getId()) )
//					.findAny();
//
//			if (transitionToChatNodeOptional.isPresent()) {
//				//we handle checkpoints here
//				NodeTransition transitionToChatNode = transitionToChatNodeOptional.get();
//				story.getSteps().add(Step.buildCheckpoint(transitionToChatNode.getTargetId()));
//			};

            story.getSteps().add(Step.buildIntent(chatNode.getId()));

            for (Utterance utterance : chatNode.getUtterances()) {
                story.getSteps().add(Step.buildAction(utterance.getId()));
            }

//			//check if the story goes to another node, if so, we add the checkpoint
//			Optional<NodeTransition> outboundTransitionOptional = nodeTransitionMap.values().stream().filter(
//							nodeTransition -> nodeTransition.getSourceId().equals(chatNode.getId()) )
//					.findAny();
//			if (outboundTransitionOptional.isPresent()) {
//				NodeTransition outboundTransition = outboundTransitionOptional.get();
//				story.getSteps().add(Step.buildCheckpoint(outboundTransition.getTargetId()));
//			}
            stories.getStories().add(story);
        }

//		//apply node transitions
//		for (NodeTransition nodeTransition : nodeTransitionMap.values()) {
//			Story target, source;
//			target = findStory(stories, nodeTransition.getTargetId());
//			String checkpoint = target.generateIfNeededAndGetInboundCheckpoint();
//
//			source = findStory(stories, nodeTransition.getSourceId());
//			source.setOutboundCheckpoint(checkpoint);
//		}

        return stories;
    }

    private Story findStory(Stories stories, String storyId) {
        Optional<Story> optionalStory = stories.getStories().stream().filter(story -> storyId.equals(story.getStory()) ).findAny();
        if (optionalStory.isPresent())
            return optionalStory.get();
        return null;
    }

    private Rules generateRules(Map<String, ChatNode> chatNodeMap, Map<String, NodeTransition> nodeTransitionMap) {
        Rules rules = new Rules();

        Rule ruleChallenge = new Rule();
        ruleChallenge.setRule("Say 'I am a bot' any time user challenges");
        ruleChallenge.getSteps().add(Step.buildIntent("bot_challenge"));
        ruleChallenge.getSteps().add(Step.buildAction("utter_iamabot"));

        Rule ruleGoodbye = new Rule();
        ruleGoodbye.setRule("Say 'I am a bot' any time user challenges");
        ruleGoodbye.getSteps().add(Step.buildIntent("goodbye"));
        ruleGoodbye.getSteps().add(Step.buildAction("utter_goodbye"));

        rules.getRules().add(ruleChallenge);
        rules.getRules().add(ruleGoodbye);

        return rules;
    }

    private List<NodeTransition> getTransitions(String sourceNodeId, Map<String, NodeTransition> nodeTransitionMap) {
        return nodeTransitionMap.values().stream()
                .filter( nodeTransition -> nodeTransition.getSourceId().equals(sourceNodeId) )
                .collect(Collectors.toList());
    }

}
