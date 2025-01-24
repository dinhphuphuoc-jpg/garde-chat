export type OpenaiFilePurpose = 'assistants' | 'assistants_output'

export interface ChatbotKnowledge {
    id?: string;
    referenceId?: string;
    chatbotId: number;
    name: string;
    knowledgeText: string;
}