import {ChatGptCompletionMessage} from "./chat-gpt-completion-message.model";
import {ChatGptCompletionFunction} from "./chat-gpt-completion-function.model";


export class ChatGptCompletion {
    model?: string;
    messages?: ChatGptCompletionMessage[];
    functions?: ChatGptCompletionFunction[];
    function_call?: string;
    temperature?: number = 1;
    top_p?: number = 1;
    n?: number = 1;
    stream?: boolean = false;
    stop?: string;
    max_tokens?: number = 16;
    presence_penalty?: number= 0;
    frequency_penalty?: number = 0.0;
    logit_bias?: object;
    user?: string;

    constructor() {
    }
}
