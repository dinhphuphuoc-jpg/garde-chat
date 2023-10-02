import {MediaContent} from "./media-content.model";
import {ChatGptCompletion} from "./chat-gpt-completion.model";
import {ChatGptCompletionLegacy} from "./chat-gpt-completion-legacy.model";

export type LlmType = 'CHATGPT' | 'CHATGPT_LEGACY' | 'LOCAL_KNOWLEDGE' | 'GOOGLE_PALM' | 'GOOGLE_BARD'

export interface ChatbotLlm {
    id?: string;
    chatbotId: number;
    name: string;
    llmType?: LlmType;
    restrictToLocalKnowledgeOnly?: boolean;
    localKnowledgeName?: string;
    chatGptCompletion?: ChatGptCompletion;
    chatGptCompletionLegacy?: ChatGptCompletionLegacy;
}
