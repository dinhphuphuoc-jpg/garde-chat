
export interface SessionRegisterModel {
    initialIntent: string;
    label: string;
    profile?: string;
    userDisplayAvatar: string;
    allowMappedTransitionInput?: boolean;
    offerMappedTransitionsInputUtterance?: boolean;
    chatbotDisplayAvatar: string;
    userDisplayName: string;
    chatbotDisplayName: string;
    callbackUrl: string;
    persistViaSftpWhenClosed?: boolean;
}
