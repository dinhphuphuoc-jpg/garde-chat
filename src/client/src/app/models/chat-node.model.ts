import {UUID} from "angular2-uuid";
import {Utterance} from "./utterance.model";
import {SlotDataEntry} from "./slotDataEntry.model";

export class ChatNode {
    id: string;
    uuid: string;
    label: string;
    callbackTriggerNode: boolean = false;
    triggerNodeDelay: number | undefined; //delay of a trigger node in minutes
    startNode: boolean = false;
    finishNode: boolean = false;
    aiAssistantNode: boolean = false;
    aiAssistantName: string | undefined;
    dataSlotPreCondition: string | undefined;
    utterances: Utterance[] = [];
    matchingExamples: string[] = [];
    slotDataEntries: SlotDataEntry[] = [];
    additionalInstructions: string | undefined;

    constructor() {
        this.id = '';
        this.uuid = UUID.UUID();
        this.label = 'New chatnode';
    }

    addText(text: string) {
        let utterance: Utterance = new Utterance();
        utterance.id = "utter_" + UUID.UUID();
        utterance.utteranceText = text;
        this.utterances.push(utterance);
    }

    addImageUtterance(image: string) {

    }

    addMatchingExample(text: string){
        this.matchingExamples.push(text);
    }

    addSlotDataEntry(slotname: string, value: string) {
        if (!slotname) {
            return;
        }

        if (!this.slotDataEntries)
            this.slotDataEntries = [];

        //this is so we prevent two or more slot data enties with the same slot name
        if ( this.slotDataEntries.find( e => e.name === slotname ) ){
            return;
        }

        let entry: SlotDataEntry = new SlotDataEntry();
        entry.name = slotname;
        entry.value = value;
        this.slotDataEntries.push(entry);
    }

    toString(): string{
        return this.label;
    }

}
