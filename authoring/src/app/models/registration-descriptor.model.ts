export interface RegistrationDescriptor {
    chatbotId: string;
    sessionId?: string;
    initialData?: Map<string, any> |any;
    startBy?: Date;
    finishBy?: Date;
    initialIntent?: string;
    callbackUrl?: string;
    persistViaSftpWhenClosed?: boolean;
    allowMappedTransitionInput?: boolean;
    offerMappedTransitionsInputUtterance?: boolean;
    userDisplayAvatar?: string;
    chatbotDisplayAvatar?: string;
    userDisplayName?: string;
    chatbotDisplayName?: string;
    createSessionSecret?: string;
    label?: string;
    profile?: string;
    smsPhoneNumber?: string;
    previousSessionIds?: string[];
}
