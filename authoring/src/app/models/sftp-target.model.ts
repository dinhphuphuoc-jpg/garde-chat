export interface SftpTarget {
    host: string;
    port: string;
    directory: string;
    username: string;
    password: string;
    sessionTimeout: number;
    channelTimeout: number;
}
