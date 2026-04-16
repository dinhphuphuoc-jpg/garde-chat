import {LiveKnowledgeProperties} from "./live-knowledge-properties.model";

export interface ChatbotKnowledge {
    id?: string;
    referenceId?: string;
    chatbotId: string;
    name: string;
    knowledgeText: string;
    knowledgeType: 'STATIC' | 'LIVEDATA';
    contentSearchType: 'SEMANTIC' | 'TEXT' | 'HYBRID';
    liveKnowledgeProperties: LiveKnowledgeProperties;
}
