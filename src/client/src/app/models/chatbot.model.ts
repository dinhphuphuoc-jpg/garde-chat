import {ChatNode} from "./chat-node.model";
import {NodeTransition} from "./node-transition.model";
import {Properties} from "./properties.model";
import {TwilioAccount} from "./twilio-account.model";

export interface Chatbot {
    id?: number;
    urlId: string;
    openAiApiKey?: string;
    title: string;
    content: string;
    chatNodes: ChatNode[];
    nodeTransitions: NodeTransition[];
    properties: Properties;
    twilioAccount: TwilioAccount;
    editable?: boolean;
    editCheckoutInfo?: string;
    editCheckoutDate?: Date;
}
