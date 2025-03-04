export interface UserDescriptor {
    id?: number;
    userName: string;
    userPwd: string;
    firstName?: string;
    lastName?: string;
    email?: string;
    phone?: string;
    comments?: string;
    roles: string[];
    enabled: boolean;
    chatbotCustodianSet?: number[];
}

