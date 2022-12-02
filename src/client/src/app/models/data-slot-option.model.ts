import {AlternateLanguageEntry} from "./alternate-language-entry.model";

export class DataSlotOption {
    label: string;
    value: string;
    alternateLanguageLabelArray?: AlternateLanguageEntry[];

    constructor(value: string, label: string) {
        this.label = label;
        this.value = value;
    }
}
