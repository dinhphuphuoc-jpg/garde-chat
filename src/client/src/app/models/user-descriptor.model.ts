export interface UserDescriptor {
    id?: string;
    userName: string;
    userPwd: string;
    firstName?: string;
    lastName?: string;
    email?: string;
    phone?: string;
    comments?: string;
    roles: string[];
    enabled: boolean;
    chatbotCustodianSet?: string[];
}

