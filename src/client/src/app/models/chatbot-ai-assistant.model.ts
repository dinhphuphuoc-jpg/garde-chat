import {ChatbotAiAssistantParameters} from "./chatbot-ai-assistant-parameters.model";

export interface ChatbotAiAssistant {
    id?: string;
    chatbotId: string;
    name: string;
    llmModel: string;
    description?: string;
    instructions?: string;
    knowledgeReferenceIds?: string[];
    parameters: ChatbotAiAssistantParameters;
    enabled: boolean;
}
