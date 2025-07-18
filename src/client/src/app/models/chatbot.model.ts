import {ChatNode} from "./chat-node.model";
import {NodeTransition} from "./node-transition.model";
import {Properties} from "./properties.model";
import {TwilioAccount} from "./twilio-account.model";
import {RedcapAccount} from "./redcap-account.model";

export interface Chatbot {
    id?: string;
    urlId: string;
    openAiApiKey?: string;
    title: string;
    content: string;
    chatNodes: ChatNode[];
    nodeTransitions: NodeTransition[];
    custodianSet: string[];
    properties: Properties;
    twilioAccount: TwilioAccount;
    redcapAccount: RedcapAccount;
    editable?: boolean;
    editCheckoutInfo?: string;
    editCheckoutDate?: Date;
    description?: string;
}
