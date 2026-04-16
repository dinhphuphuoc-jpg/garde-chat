import {ChatNode} from "./chat-node.model";
import {NodeTransition} from "./node-transition.model";
import {Properties} from "./properties.model";
import {TwilioAccount} from "./twilio-account.model";
import {RedcapAccount} from "./redcap-account.model";
import {ChatbotEditLock} from './chatbot-edit-lock.model';
import {LlmModelConfig} from './llm-model-config.model';

export interface Chatbot {
    id?: string;
    urlId: string;
    title: string;
    content: string;
    chatNodes: ChatNode[];
    nodeTransitions: NodeTransition[];
    custodianSet: string[];
    properties: Properties;
    twilioAccount: TwilioAccount;
    redcapAccount: RedcapAccount;
    editLock?: ChatbotEditLock;
    editable?: boolean;
    description?: string;
}
