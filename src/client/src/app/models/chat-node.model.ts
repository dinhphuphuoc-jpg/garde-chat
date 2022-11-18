import {UUID} from "angular2-uuid";
import {Utterance} from "./utterance.model";
import {SlotDataEntry} from "./slotDataEntry.model";

export class ChatNode {
    id: string;
    label: string;
    startNode: boolean = false;
    finishNode: boolean = false;
    dataSlotPreCondition: string | undefined;
    utterances: Utterance[] = [];
    matchingExamples: string[] = [];
    slotDataEntries: SlotDataEntry[] = [];

    constructor() {
        this.id = UUID.UUID();
        this.label = 'New chatnode';
    }

    addText(text: string) {
        let utterance: Utterance = new Utterance();
        utterance.id = "utter_" + UUID.UUID();

        // if (text.startsWith("image|")) {
        //     // utterance.utteranceText = "Image";
        //     utterance.utteranceImage = text.split("|")[1];
        // } else if (text.startsWith("youtubevideo|")) {
        //     utterance.utteranceYoutubeVideo = {
        //         videoId: text.split("|")[1],
        //         allowFastForward: false,
        //         mustWatchUntilEnd: true
        //     }
        //
        // } else {
            utterance.utteranceText = text;
        // }

        this.utterances.push(utterance);
    }

    addImageUtterance(image: string) {

    }

    addImage(image: string) {
        let utterance: Utterance = new Utterance();
        utterance.id = "utter_" + UUID.UUID();
        utterance.utteranceImage = image
        this.utterances.push(utterance);
    }

    addYoutubeVideo(videoId: string) {
        let utterance: Utterance = new Utterance();
        utterance.id = "utter_" + UUID.UUID();
        utterance.utteranceYoutubeVideo = {
            videoId: videoId,
            allowFastForward: false,
            mustWatchUntilEnd: true,
        }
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

        let entry: SlotDataEntry = new SlotDataEntry();
        entry.name = slotname;
        entry.value = value;
        this.slotDataEntries.push(entry);
    }

    toString(): string{
        return this.label;
    }

}
