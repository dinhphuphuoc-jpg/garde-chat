import {ChatNode} from "./chat-node.model";
import {NodeTransition} from "./node-transition.model";
import {Properties} from "./properties.model";

export interface Chatbot {
    id?: number;
    urlId: string;
    openAiApiKey?: string;
    title: string;
    content: string;
    rasaServerUrl: string;
    chatNodes: ChatNode[];
    nodeTransitions: NodeTransition[];
    properties: Properties;
}
