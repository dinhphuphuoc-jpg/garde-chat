
export class ChatGptCompletionLegacy {
    model?: string;
    prompt?: string;
    suffix?: string;
    max_tokens?: number = 16;
    temperature?: number = 1;
    top_p?: number = 1;
    n?: number  = 1;
    stream?: boolean = false;
    logprobs?: number;
    echo?: boolean = false;
    stop?: string;
    presence_penalty?: number =0;
    frequency_penalty?: number = 0;
    best_of: number = 1;
    // logit_bias: object[] = [];
    user?: string;


    constructor() {
    }
}
