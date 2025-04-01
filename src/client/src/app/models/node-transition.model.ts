import {UUID} from "angular2-uuid";
import {AlternateLanguageEntry} from "./alternate-language-entry.model";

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
    llmModelDataSlot?: string;

    constructor(text: string, sourceId: string, targetId: string) {
        this.id = UUID.UUID();
        this.text = text;
        this.sourceId = sourceId;
        this.targetId = targetId;
    }
}
