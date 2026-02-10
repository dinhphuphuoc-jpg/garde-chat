import {DataSlot} from "./data-slot.model";
import {SessionRegisterModel} from "./session-register.model";
import {SftpTarget} from "./sftp-target.model";
import {LoggingConfig} from './logging-config';

export interface Properties {
    dataSlots: DataSlot[];
    initialSession: SessionRegisterModel;
    createSessionSecret: string;
    allowAnonymousSession: boolean;
    maxHoursDurationAnonymousSession: number;
    maxOpenAnonymousSessions: number;
    botTypingCharactersPerSecond: number;
    readDelayCharactersPerSecond: number;
    sftpTarget?: SftpTarget;
    loggingConfig?: LoggingConfig;
}
