import {UUID} from "angular2-uuid";
import {DataSlot} from "./data-slot.model";

export class NodeTransition {
    id: string;
    text: string;
    sourceId: string;
    targetId: string;
    dataSlot: string | undefined;
    dataSlotOptions: string[] | number[] | boolean [] | undefined;

    constructor(text: string, sourceId: string, targetId: string) {
        this.id = UUID.UUID();
        this.text = text;
        this.sourceId = sourceId;
        this.targetId = targetId;
    }
}
