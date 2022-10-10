import {DataSlot} from "./data-slot.model";
import {SessionRegisterModel} from "./session-register.model";

export interface Properties {
    dataSlots: DataSlot[];
    initialSession: SessionRegisterModel;
    createSessionSecret: string;
    allowAnonymousSession: boolean;
    maxHoursDurationAnonymousSession: number;
    maxOpenAnonymousSessions: number;
    botTypingCharactersPerSecond: number;
}
