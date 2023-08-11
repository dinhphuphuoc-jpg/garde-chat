import { Injectable } from '@angular/core';
import {ChatNode} from "../models/chat-node.model";
import {NodeTransition} from "../models/node-transition.model";
import {Domain} from "../rasamodels/domain.model";
import {Response} from "../rasamodels/response.model";
import {ResponseButton} from "../rasamodels/response-button.model";
import {Nlu} from "../rasamodels/nlu.model";
import {Intent} from "../rasamodels/intent.model";
import {Stories} from "../rasamodels/stories.model";
import {Step} from "../rasamodels/step.model";
import {Rules} from "../rasamodels/rules.model";
import {Rule} from "../rasamodels/rule.model";
import {Chatbot} from "../models/chatbot.model";
import {DomainIntent} from "../rasamodels/domainIntent.model";
import {DataSlot} from "../models/data-slot.model";
import {DomainSlot} from "../rasamodels/domainSlot.model";
import {YoutubeVideo} from "../rasamodels/youtube-video.model";
import {AlternateLanguageEntry} from "../models/alternate-language-entry.model";
import {ChatbotMedia} from "../models/chatbot-media.model";
import {SlotDataEntry} from "../models/slotDataEntry.model";
import {Utterance} from "../models/utterance.model";

@Injectable({
  providedIn: 'root'
})
export class RasaModelBuilderService {

  constructor() { }

  buildRasaModel(chatBot: Chatbot, chatbotMediaList: ChatbotMedia[]): string {
    let chatNodeMap: Map<string, ChatNode> = new Map<string, ChatNode>();
    let nodeTransitionMap: Map<string, NodeTransition> = new Map<string, NodeTransition>();

    chatBot.chatNodes.forEach(chatNode => chatNodeMap.set( chatNode.id, chatNode ));
    chatBot.nodeTransitions.forEach(nodeTransition => nodeTransitionMap.set( nodeTransition.id, nodeTransition ));

    let domain: Domain = this.generateDomain(chatNodeMap, nodeTransitionMap, chatBot.properties.dataSlots, chatbotMediaList);
    let nlu: Nlu = this.generateNlu(chatNodeMap);
    let stories: Stories = this.generateStories(chatNodeMap, nodeTransitionMap);
    let rules: Rules = this.generateRules(chatNodeMap, nodeTransitionMap, domain);
    let config: string = this.generateConfig();

    let consolidatedString: string;
    consolidatedString = domain.toYaml() + "\n\n" + nlu.toYaml() + "\n\n"+ rules.toYaml() + "\n\n" + stories.toYaml() + "\n\n" + config;

    return consolidatedString;
  }

  findChatbotMediaByName(mediaName: string | undefined, chatbotMediaList: ChatbotMedia[]) : ChatbotMedia | undefined {
    if (!mediaName) {
      return undefined;
    }

    return chatbotMediaList.find(media => media.name === mediaName);
  }

  private generateDomain(chatNodeMap: Map<string, ChatNode>, nodeTransitionMap: Map<string, NodeTransition>, dataSlots: DataSlot[], chatbotMediaList: ChatbotMedia[]): Domain {
    let domain: Domain = new Domain();

    //we always check if there's a need to add a language slot and LLM slot
    if (!dataSlots) {
      dataSlots = [];
    }
    if (!dataSlots.find( (ds) => ds.name === 'language' )) {
      let languageDataSlot: DataSlot = {
        name: 'language',
        dataType: "TEXT",
        initialValue: undefined
      };
      dataSlots.push(languageDataSlot);
    }

    if (!dataSlots.find( (ds) => ds.name === 'openchattext' )) {
      let openChatTextDataSlot: DataSlot = {
        name: 'openchattext',
        dataType: "TEXT",
        initialValue: undefined
      };
      dataSlots.push(openChatTextDataSlot);
    }

    if (!dataSlots.find( (ds) => ds.name === 'llm_utterance_reference' )) {
      let llmUtteranceSlotReferenceTextDataSlot: DataSlot = {
        name: 'llm_utterance_reference',
        dataType: "TEXT",
        initialValue: undefined
      };
      dataSlots.push(llmUtteranceSlotReferenceTextDataSlot);
    }





    let botChallengeIntent: DomainIntent = new DomainIntent();
    botChallengeIntent.intent = "bot_challenge";
    let goodbyeIntent: DomainIntent = new DomainIntent();
    goodbyeIntent.intent = "goodbye";
    domain.intents.push(botChallengeIntent);
    domain.intents.push(goodbyeIntent);
    chatNodeMap.forEach((chatNode, chatNodeId) => {

      let intent: DomainIntent = new DomainIntent();
      intent.intent = chatNode.id;
      if (chatNode.dataSlotPreCondition) {
        intent.entities.push(chatNode.dataSlotPreCondition);
      }
      domain.intents.push(intent);
      if (chatNode.llmNode && chatNode.llmId) {
        let llmIntent: DomainIntent = new DomainIntent();
        llmIntent.intent = "rule-llm-" + chatNode.llmId;
        domain.intents.push(llmIntent);
      }
    });

    //populate entities from slots
    dataSlots.forEach( dataSlot => {
      domain.entities.push(dataSlot.name);
    });

    //slots
    //populate slots in the domain from slots array
    dataSlots.forEach( dataSlot => {
      let domainSlot: DomainSlot = new DomainSlot();
      domainSlot.name  = dataSlot.name;
      let slotType: string;
      switch (dataSlot.dataType) {
        case "BOOLEAN":
          slotType = 'bool';
          break;
        case "NUMERIC":
          slotType = 'float';
          break;
        case "TEXT":
          slotType = 'text';
          break;
        default:
          slotType = 'text';
          break;
      }
      domainSlot.type = slotType;
      domain.slots.push(domainSlot);
    });


    let slotDataEntryActions: string[] = [];
    let llmActions: string[] = [];

    chatNodeMap.forEach((chatNode, chatNodeId) => {
      chatNode.utterances.forEach(utterance => {
        let utterId: string | undefined = utterance.id;
        let utterText: string | undefined = utterance.utteranceText;
        let utterAlternateLanguageTextArray: AlternateLanguageEntry[] | undefined = utterance.alternateLanguageArray;
        let profile: string | undefined = utterance.profile;
        let chatbotMedia: ChatbotMedia | undefined = this.findChatbotMediaByName(utterance.mediaName, chatbotMediaList);

        let response: Response = new Response();
        response.utter = utterId;
        response.chatbotMedia = chatbotMedia
        response.text = utterText;
        response.alternateLanguageArray = utterAlternateLanguageTextArray;
        response.profile = profile;
        domain.responses.push(response);
      });


      //check if the node has a transition to another node, if so we create the button options.
      let outboundTransitions: NodeTransition[] = this.getTransitions(chatNode.id, nodeTransitionMap);

      //sort the outbound transitions according to the sequence
      outboundTransitions = outboundTransitions.sort((a, b) => {
        if (!(a.sequence && b.sequence)) {
          return -1;
        }
        return Number(a.sequence) < Number(b.sequence) ? -1 : 0 ;
      });

      for (let nodeTransition of outboundTransitions) {
      // outboundTransitions.forEach(nodeTransition => {
        let numberOfResponses: number = domain.responses.length;
        let numberOfLlmResponse: number = 0;
        if (numberOfResponses > 0) {
          let lastResponse:Response = domain.responses[numberOfResponses-1];

          //check if the node transition contains options
          if (nodeTransition.dataSlot) {
            nodeTransition.dataSlotOptions.forEach( dataSlotOption => {
              let responseButton: ResponseButton = new ResponseButton();
              responseButton.title = '"' + dataSlotOption.label + '"';
              responseButton.profile = nodeTransition.profile;
              let targetNode: ChatNode | undefined = chatNodeMap.get(nodeTransition.targetId);
              responseButton.payload = "/" + targetNode?.id + '{"' + nodeTransition.dataSlot + '":"' + dataSlotOption.value + '"}';
              lastResponse.buttons.push(responseButton);

              //add response buttons for other languages if any:
              dataSlotOption.alternateLanguageLabelArray?.forEach((altDataSlotOption) => {
                let altResponseButton: ResponseButton = new ResponseButton();
                altResponseButton.language = altDataSlotOption.code;
                altResponseButton.title = '"' + altDataSlotOption.value + '"';
                altResponseButton.payload = responseButton.payload;
                lastResponse.buttons.push(altResponseButton);
              });

            });

          } else {
            let responseButton: ResponseButton = new ResponseButton();
            responseButton.title = nodeTransition.text;
            let targetNode: ChatNode | undefined = chatNodeMap.get(nodeTransition.targetId);
            responseButton.payload = "/" + targetNode?.id;
            responseButton.profile = nodeTransition.profile;
            responseButton.language = 'default';
            lastResponse.buttons.push(responseButton);

            //add response buttons for other languages
            nodeTransition.alternateLanguageLabelArray?.forEach( (altLanguage) =>{
              let altLanguageResponseButton = new ResponseButton();
              altLanguageResponseButton.language = altLanguage.code;
              altLanguageResponseButton.title = altLanguage.value;
              altLanguageResponseButton.profile = nodeTransition.profile;
              altLanguageResponseButton.payload = responseButton.payload;
              lastResponse.buttons.push(altLanguageResponseButton);
            });
          }

          if (chatNode.llmNode && chatNode.llmId && numberOfLlmResponse === 0) {
            //check if a response for llm is already there, if not then add.
            if ( !lastResponse.buttons.find( resp => resp.payload?.startsWith("/rule-llm-") )) {
              //add a button for the free text for the LLM
              let llmResponseButton: ResponseButton = new ResponseButton();
              llmResponseButton.title = 'FREE_TEXT_ENTRY';
              llmResponseButton.payload = '/rule-llm-' + chatNode.llmId + '{"openchattext":"FREE_TEXT_ENTRY"}';
              lastResponse.buttons.push(llmResponseButton);
            }
          }

        }
      }
      //);

      //fill slotDataEntryActions - add along utterances
      if (chatNode.slotDataEntries && chatNode.slotDataEntries.length > 0) {
        let slotDataEntries: string = JSON.stringify(chatNode.slotDataEntries);
        slotDataEntries = btoa(slotDataEntries);
        slotDataEntryActions.push("action_setslot_" + slotDataEntries);
      }

      //fill llmActions - add along utterances
      if (chatNode.llmNode && chatNode.llmId) {
        llmActions.push("action_llm_" + chatNode.llmId);
      }

    });


    /*ADD THE DEFAULT RESPONSES AS IT SEEMS RASA NEEDS THEM*/
    let goodbyeResponse: Response = new Response();
    goodbyeResponse.text = "This chatbot session is no longer active. Goodbye!";
    goodbyeResponse.utter = "utter_goodbye";
    domain.responses.push(goodbyeResponse);

    let iamabotResponse: Response = new Response();
    iamabotResponse.text = "I am a bot, powered by UofU";
    iamabotResponse.utter = "utter_iamabot";
    domain.responses.push(iamabotResponse);

    for (let i=0; i< domain.intents.length; i++) {
      domain.actions.push("action_custom_flowcheck_"+i);
    }
    domain.actions.push("action_custom_fallback");
    domain.actions.push("action_story_end");
    domain.actions.push("action_start");
    domain.actions.push("action_finish");
    domain.actions.push("action_validate_slot_mappings");

    //add the actions for the slot settings
    slotDataEntryActions.forEach( slotDataEntryAction => domain.actions.push(slotDataEntryAction));
    //add the actions for the llm
    llmActions.forEach( llmAction => domain.actions.push(llmAction));

    domain.responses.forEach( response => {
      if (response.utter)
        domain.actions.push(response.utter);
    });



    return domain;
  }

  private generateNlu(chatNodeMap: Map<string, ChatNode>): Nlu {
    let nlu: Nlu = new Nlu();

    chatNodeMap.forEach(chatNode => {
      if (chatNode.matchingExamples.length === 0 )
        return;
      let intent: Intent = new Intent();
      intent.intent = chatNode.id;
      chatNode.matchingExamples.forEach( example => intent.examples.push(example) );
      nlu.intents.push(intent);
    });
    
    let goodbye: Intent = new Intent();
    goodbye.intent = "goodbye";
    goodbye.examples.push("good bye");
    goodbye.examples.push("see you later");
    goodbye.examples.push("good night");
    goodbye.examples.push("goodbye");
    goodbye.examples.push("have a nice day");
    goodbye.examples.push("see you around");
    goodbye.examples.push("bye bye");
    goodbye.examples.push("see you later");
    
    let botChallenge: Intent = new Intent();
    botChallenge.intent = "bot_challenge";
    botChallenge.examples.push("are you a bot?");
    botChallenge.examples.push("are you a human?");
    botChallenge.examples.push("am I talking to a bot?");
    botChallenge.examples.push("am I talking to a human?");

    nlu.intents.push(goodbye);
    nlu.intents.push(botChallenge);

    return nlu;
  }

  private generateStories(chatNodeMap: Map<string, ChatNode>, nodeTransitionMap: Map<string, NodeTransition>): Stories {
    let stories: Stories = new Stories();
    // let i: number = 0;
    // chatNodeMap.forEach(chatNode => {
    //   let story: Story = new Story();
    //   story.story = chatNode.id;
    //
    //   story.steps.push(Step.buildIntent(chatNode.id));
    //   story.steps.push(Step.buildAction("action_custom_flowcheck_"+ i++));
    //
    //
    //   chatNode.utterances.forEach(utterance => {
    //     if (utterance.id)
    //       story.steps.push(Step.buildAction(utterance.id));
    //   });
    //
    //   stories.stories.push(story);
    // });
    return stories;
  }

  private generateRules(chatNodeMap: Map<string, ChatNode>, nodeTransitionMap: Map<string, NodeTransition>, domain: Domain): Rules {
    let rules: Rules = new Rules();

    let ruleChallenge: Rule = new Rule();
    ruleChallenge.rule = "Say 'I am a bot' any time user challenges";
    ruleChallenge.steps.push(Step.buildIntent("bot_challenge"));
    ruleChallenge.steps.push(Step.buildAction("utter_iamabot"));

    let ruleGoodbye: Rule = new Rule();
    ruleGoodbye.rule = "Say 'I am a bot' any time user challenges";
    ruleGoodbye.steps.push(Step.buildIntent("goodbye"));
    ruleGoodbye.steps.push(Step.buildAction("utter_goodbye"));

    let ruleDefaultFallback: Rule = new Rule();
    ruleDefaultFallback.rule = "Ask the user to rephrase whenever they send a message with low NLU confidence";
    ruleDefaultFallback.steps.push(Step.buildIntent("nlu_fallback"));
    ruleDefaultFallback.steps.push(Step.buildAction("action_custom_fallback"));


    rules.rules.push(ruleChallenge);
    rules.rules.push(ruleGoodbye);
    rules.rules.push(ruleDefaultFallback);

    //this section is to create rules for each LLM node
    chatNodeMap.forEach(chatNode => {
      if (!chatNode.llmNode || !chatNode.llmId)
        return;
      let llmRule: Rule = new Rule();
      let llmRuleId: string = "rule-llm-"+chatNode.llmId;
      llmRule.rule = llmRuleId;
      llmRule.steps.push( Step.buildIntent(llmRuleId) );

      llmRule.steps.push( Step.buildAction("action_llm_" + chatNode.llmId) );
      llmRule.steps.push(Step.buildAction("action_story_end"));
      rules.rules.push(llmRule);
    });



      /**/
    let i: number = 0;
    chatNodeMap.forEach(chatNode => {
      let rule: Rule = new Rule();
      rule.rule = chatNode.id;

      rule.steps.push(Step.buildIntent(chatNode.id));
      if (chatNode.startNode) {
        rule.steps.push(Step.buildAction("action_start"));
      }
      rule.steps.push(Step.buildAction("action_custom_flowcheck_"+ i++));

      //fill slotDataEntryActions - add along utterances
      if (chatNode.slotDataEntries && chatNode.slotDataEntries.length > 0) {
        let slotDataEntries: string = JSON.stringify(chatNode.slotDataEntries);
        slotDataEntries = btoa(slotDataEntries);
        rule.steps.push(Step.buildAction("action_setslot_" + slotDataEntries));
      }



      for (let i = 0; i < chatNode.utterances.length; i++) {
        let utterance: Utterance = chatNode.utterances[i];
        if (utterance.id) {
          //check if the last utterance should add an action to set the llm reference slot
          if (chatNode.llmNode && chatNode.llmId) {//set dataslot to track the utterance id so the action server knows where to get the buttons from
            let slotDataEntries: SlotDataEntry[] = [];
            let slotDataEntry: SlotDataEntry = new SlotDataEntry();
            slotDataEntry.name = "llm_utterance_reference";
            slotDataEntry.value = utterance.id;
            slotDataEntries.push(slotDataEntry)
            let slotDataEntriesStringfy: string = JSON.stringify(slotDataEntries);
            slotDataEntriesStringfy = btoa(slotDataEntriesStringfy);
            domain.actions.push("action_setslot_" + slotDataEntriesStringfy);
            rule.steps.push(Step.buildAction("action_setslot_" + slotDataEntriesStringfy));
          }

          rule.steps.push(Step.buildAction(utterance.id));

        }

      }

      rule.steps.push(Step.buildAction("action_story_end"));
      rules.rules.push(rule);

      if (chatNode.finishNode) {
        rule.steps.push(Step.buildAction("action_finish"));
      }

    });




    return rules;
  }

  private generateConfig(): string {
    let config: string = "";

    config = "language: en\n" +
        "\n" +
        "\n" +
        "policies:\n" +
        "  - name: MemoizationPolicy\n" +
        "  - name: RulePolicy\n" +
        "  - name: UnexpecTEDIntentPolicy\n" +
        "    max_history: 5\n" +
        "    epochs: 100\n" +
        "  - name: TEDPolicy\n" +
        "    max_history: 5\n" +
        "    epochs: 100\n" +
        "    constrain_similarities: true\n" +
        "\n" +
        "\n" +
        "pipeline:\n" +
        "  - name: WhitespaceTokenizer\n" +
        "  - name: RegexFeaturizer\n" +
        "  - name: LexicalSyntacticFeaturizer\n" +
        "  - name: CountVectorsFeaturizer\n" +
        "  - name: CountVectorsFeaturizer\n" +
        "    analyzer: char_wb\n" +
        "    min_ngram: 1\n" +
        "    max_ngram: 4\n" +
        "  - name: DIETClassifier\n" +
        "    epochs: 100\n" +
        "    constrain_similarities: true\n" +
        "  - name: EntitySynonymMapper\n" +
        "  - name: ResponseSelector\n" +
        "    epochs: 100\n" +
        "    constrain_similarities: true\n" +
        "  - name: FallbackClassifier\n" +
        "    threshold: 0.5\n" +
        "    ambiguity_threshold: 0.1\n\n";
    return config;

  }

  private getTransitions(sourceNodeId: string, nodeTransitionMap:Map<String, NodeTransition>): NodeTransition[] {
    let transitions: NodeTransition[] = [];
    nodeTransitionMap.forEach( nodeTransition => {
      if (nodeTransition.sourceId === sourceNodeId) {
        transitions.push(nodeTransition);
      }
    });
    return transitions;
  }


}
