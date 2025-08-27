import {UUID} from "angular2-uuid";
import {AlternateLanguageEntry} from "./alternate-language-entry.model";
import {NodeTransitionDataSlotOption} from "./node-transition-dataslot-option.model";

export class NodeTransition {
    id: string;
    text: string;
    alternateLanguageLabelArray?: AlternateLanguageEntry[];
    passThroughTransition?: boolean;
    sourceId: string;
    targetId: string;
    sequence: number | undefined;
    profile?: string;
    dataSlot?: string;
    transitionDataSlotOptions: NodeTransitionDataSlotOption[] = [];
    llmModelDataSlot?: string;
    // New property to define data slot handling
    dataSlotSettingType?: 'LLM' | 'BUTTONS';
    conditionExpression?: string;

    constructor(text: string, sourceId: string, targetId: string, id?: string) {
        if (!id) {
            this.id = UUID.UUID();
        } else {
            this.id = id;
        }

        this.text = text;
        this.sourceId = sourceId;
        this.targetId = targetId;
    }
}
