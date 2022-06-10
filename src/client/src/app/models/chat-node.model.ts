import {UUID} from "angular2-uuid";
import {Utterance} from "./utterance.model";

export class ChatNode {
    id: string;
    label: string;
    startNode: boolean = false;
    finishNode: boolean = false;
    dataSlotPreCondition: string | undefined;
    utterances: Utterance[] = [];
    matchingExamples: string[] = [];

    constructor() {
        this.id = UUID.UUID();
        this.label = 'New chatnode';
    }

    addText(text: string) {
        let utterance: Utterance = new Utterance();
        utterance.id = "utter_" + UUID.UUID();
        utterance.utteranceText = text
        this.utterances.push(utterance);
    }

    addMatchingExample(text: string){
        this.matchingExamples.push(text);
    }

    toString(): string{
        return this.label;
    }

}
