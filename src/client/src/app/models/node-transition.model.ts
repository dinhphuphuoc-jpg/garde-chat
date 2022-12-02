import {UUID} from "angular2-uuid";
import {DataSlotOption} from "./data-slot-option.model";

export class NodeTransition {
    id: string;
    text: string;
    alternateLanguageTextMap?: Map<string, string>;
    sourceId: string;
    targetId: string;
    sequence: number | undefined;
    dataSlot?: string;
    dataSlotOptions: DataSlotOption[] = [];
    allowFreeTextEntry: boolean;

    constructor(text: string, sourceId: string, targetId: string) {
        this.id = UUID.UUID();
        this.text = text;
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.allowFreeTextEntry = false;
    }
}
