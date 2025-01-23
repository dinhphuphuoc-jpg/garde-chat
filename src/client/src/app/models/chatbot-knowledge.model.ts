export type OpenaiFilePurpose = 'assistants' | 'assistants_output'

export interface ChatbotKnowledge {
    id?: string;
    referenceId?: string;
    chatbotId: number;
    name: string;
    knowledgeText: string;

    //OpenAi properties
    openaiPurpose?: OpenaiFilePurpose;
    openaiFileId?: string;
    openaiFileName?: string;
    openaiCreatedAt?: number;
    openaiBytes?: number;
    synchronizedWithOpenai?: boolean;
    localOnly?: boolean;
}
