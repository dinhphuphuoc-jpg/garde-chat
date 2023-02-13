
export interface SessionRegisterModel {
    initialIntent: string;
    label: string;
    profile?: string;
    userDisplayAvatar: string;
    chatbotDisplayAvatar: string;
    userDisplayName: string;
    chatbotDisplayName: string;
    callbackUrl: string;
    persistViaSftpWhenClosed?: boolean;
}
