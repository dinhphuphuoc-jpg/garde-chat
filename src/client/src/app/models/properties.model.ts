import {DataSlot} from "./data-slot.model";
import {SessionRegisterModel} from "./session-register.model";

export interface Properties {
    dataSlots: DataSlot[];
    initialSession: SessionRegisterModel;
    allowAnonymousSession: boolean;
    maxHoursDurationAnonymousSession: number;
    maxOpenAnonymousSessions: number;
}
