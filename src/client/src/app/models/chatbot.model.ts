import {ChatNode} from "./chat-node.model";
import {NodeTransition} from "./node-transition.model";

export interface Chatbot {
    id?: number;
    title: string;
    content: string;
    chatNodes: ChatNode[];
    nodeTransitions: NodeTransition[];
}
