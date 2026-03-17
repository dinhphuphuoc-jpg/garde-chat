import { v4 as uuidv4 } from 'uuid';
import {Utterance} from "./utterance.model";
import {ParamEntry} from "./param-entry.model";

export class ChatNode {
    id: string;
    uuid: string;
    label: string;
    callbackTriggerNode: boolean = false;
    triggerNodeDelay: number | undefined; //delay of a trigger node in minutes
    startNode: boolean = false;
    decisionNode: boolean = false;
    finishNode: boolean = false;
    aiAssistantNode: boolean = false;
    aiAssistantName: string | undefined;
    useConversationHistory: boolean | undefined = false;
    dataSlotPreCondition: string | undefined;
    utterances: Utterance[] = [];
    matchingExamples: string[] = [];
    slotDataEntries: ParamEntry[] = [];
    additionalInstructions: string | undefined;

    constructor() {
        this.id = '';
        this.uuid = uuidv4();
        this.label = 'New chatnode';
    }

    addText(text: string) {
        let utterance: Utterance = new Utterance();
        utterance.id = "utter_" + uuidv4();
        utterance.utteranceText = text;
        this.utterances.push(utterance);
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

        let entry: ParamEntry = new ParamEntry();
        entry.name = slotname;
        entry.value = value;
        this.slotDataEntries.push(entry);
    }

    toString(): string{
        return this.label;
    }

}
