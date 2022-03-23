import {UUID} from "angular2-uuid";
import {Utterance} from "./utterance.model";

export class ChatNode {
    id: string;
    utterances: Utterance[] = [];
    matchingExamples: string[] = [];

    constructor() {
        this.id = UUID.UUID();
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

}
