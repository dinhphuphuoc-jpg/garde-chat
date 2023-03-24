export interface UserDescriptor {
    id?: number;
    userName: string;
    userPwd: string;
    roles: string[];
    enabled: boolean;
    chatbotCustodianSet?: number[];
}

