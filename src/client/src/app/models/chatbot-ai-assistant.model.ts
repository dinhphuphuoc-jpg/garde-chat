export interface ChatbotAiAssistant {

    id?: string;
    chatbotId: number;
    openaiId?: string;
    openaiObject?: string;//this should be always set to assistant
    openaiCreatedAt?: number;
    openaiName: string;
    openaiModel: string;
    openaiDescription?: string;
    openaiInstructions?: string;
    openaiTools: any[];
    knowledgeReferenceIds?: string[];
    openaiMetadataJson?: string;

}
