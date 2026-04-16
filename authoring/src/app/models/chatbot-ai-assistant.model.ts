import {ChatbotAiAssistantParameters} from "./chatbot-ai-assistant-parameters.model";

export interface ChatbotAiAssistant {
    id?: string;
    chatbotId: string;
    name: string;
    llmModelConfigName: string;
    description?: string;
    instructions?: string;
    knowledgeReferenceIds?: string[];
    parameters: ChatbotAiAssistantParameters;
    enabled: boolean;
}
