import {UUID} from "angular2-uuid";

export class NodeTransition {
    id: string;
    text: string;
    sourceId: string;
    targetId: string;
    dataSlot: string | undefined;
    dataSlotOptions: string[] = [];
    allowFreeTextEntry: boolean;

    constructor(text: string, sourceId: string, targetId: string) {
        this.id = UUID.UUID();
        this.text = text;
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.allowFreeTextEntry = false;
    }
}
