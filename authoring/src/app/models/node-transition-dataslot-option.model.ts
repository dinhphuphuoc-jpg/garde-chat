import {AlternateLanguageEntry} from "./alternate-language-entry.model";
import {DataSlotOptionPayload} from "./dataslot-option-payload.model";

export class NodeTransitionDataSlotOption {
    label: string;
    alternateLanguageArray?: AlternateLanguageEntry[];
    dataSlotPayloadOptions: DataSlotOptionPayload[] = []

    constructor() {
        this.label = '';
    }
}
