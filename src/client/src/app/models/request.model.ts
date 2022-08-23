export interface Request {
    id?: number;
    userName: string;
    userPwd: string;
    roles: string[];
    isEnabled?: boolean;
}

