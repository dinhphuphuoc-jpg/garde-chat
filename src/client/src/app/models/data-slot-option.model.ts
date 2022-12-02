
export class DataSlotOption {
    label: string;
    value: string;
    alternateLanguageLabelMap?: Map<string, string>;

    constructor(value: string, label: string) {
        this.label = label;
        this.value = value;
    }
}
