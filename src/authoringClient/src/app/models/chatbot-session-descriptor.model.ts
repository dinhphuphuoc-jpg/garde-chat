export interface ChatbotSessionDescriptor {
    sessionId: string;
    label: string;
    createTsMillis: number;
    finishTsMillis: number;
    status: string;
    statusReason: string;
    userDisplayName: string;
    chatbotDisplayName: string;
    userDisplayAvatar: string;
    chatbotDisplayAvatar: string;
    allowMappedTransitionInput: boolean;
    offerMappedTransitionsInputUtterance: boolean;
    profile: string;
    data: { [key: string]: any };
    transcript: any;
}