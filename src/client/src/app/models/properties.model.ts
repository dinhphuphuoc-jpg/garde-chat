import {ChatNode} from "./chat-node.model";
import {NodeTransition} from "./node-transition.model";
import {DataSlot} from "./data-slot.model";
import {SessionRegisterModel} from "./session-register.model";

export interface Properties {
    dataSlots: DataSlot[];
    initialDemoSession: SessionRegisterModel;
}
