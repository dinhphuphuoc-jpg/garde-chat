import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {ChatNode} from "../models/chat-node.model";
import {COMMA, ENTER} from "@angular/cdk/keycodes";
import {MatChipInputEvent} from "@angular/material/chips";
import {Utterance} from "../models/utterance.model";
import {DataSlot} from "../models/data-slot.model";
import {SlotDataEntry} from "../models/slotDataEntry.model";
import {UserDescriptor} from "../models/user-descriptor.model";

@Component({
  selector: 'app-dialog-edit-chatnode',
  templateUrl: './dialog-edit-chatnode.component.html',
  styleUrls: ['./dialog-edit-chatnode.component.scss']
})
export class DialogEditChatnodeComponent implements OnInit {
  addOnBlur:boolean = true;
  readonly separatorKeysCodes = [ENTER] as const;
  chatNode: ChatNode;
  dataSlots: DataSlot[];
  dataSlotsOptionsArray: string[];

  constructor(
      public dialogRef: MatDialogRef<DialogEditChatnodeComponent>,
      @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatNode = data.chatNode;
    this.dataSlots = data.dataSlots;
    this.dataSlotsOptionsArray = [];
    this.dataSlots.forEach( dataSlot => this.dataSlotsOptionsArray.push(dataSlot.name) );
  }

  ngOnInit() {
  }

  updateDataSlot(event: any) {
    if (event.value === "None") {
      this.chatNode.dataSlotPreCondition = undefined;
    } else {
      this.chatNode.dataSlotPreCondition = event.value;
    }
  }

  addSlotDataEntry(dataSlotName: string){
    this.chatNode.addSlotDataEntry(dataSlotName, "");
  }

  removeSlotDataEntry(slotName: string | undefined) {
    let slotDataEntry: SlotDataEntry | undefined = this.chatNode.slotDataEntries.find( e => e.name === slotName );
    if (!slotDataEntry)
      return;
    let index: number = this.chatNode.slotDataEntries.indexOf(slotDataEntry);
    this.chatNode.slotDataEntries.splice(index, 1);
  }

  setIdFromLabel() {
    this.chatNode.id = this.chatNode.label.toLowerCase().replace(/ /g, '-');
  }

  addExample(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();
    if (value) {
      this.chatNode.addMatchingExample(value);
    }
    event.chipInput!.clear();
  }

  addUtterance(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();
    if (value && this.chatNode.utterances && this.chatNode.utterances.length >= 7) {
      alert('No more than 7 utterances (bot responses) are allowed per chat node');
      event.chipInput!.clear();
      return;
    }

    if (value) {
      this.chatNode.addText(value);
    }
    event.chipInput!.clear();
  }


  setYoutubeVideoUtteranceClick(utterance: Utterance) {
    let videoId = prompt('Enter video ID:', utterance.utteranceYoutubeVideo?.videoId);
    if (videoId) {
      if (!utterance.utteranceYoutubeVideo) {
        utterance.utteranceYoutubeVideo = {
          videoId: videoId,
          allowFastForward: false,
          mustWatchUntilEnd: true,
        }
      }
      else {
        utterance.utteranceYoutubeVideo.videoId = videoId;
      }
    }
  }

  setImageUtteranceClick(utterance: Utterance) {
    let newImage = prompt('Enter image:', utterance.utteranceImage);
    if (newImage) {
      utterance.utteranceImage = newImage;
    }
  }

  editUtteranceTextClick(utterance: Utterance) {
    let newText = prompt('Enter image:', utterance.utteranceText);
    if (newText) {
      utterance.utteranceText = newText;
    }
  }


  clearImageUtteranceClick(utterance: Utterance) {
    utterance.utteranceImage = undefined;
  }

  clearYoutubeVideoUtteranceClick(utterance: Utterance) {
    utterance.utteranceYoutubeVideo = undefined;
  }


  removeExample(example: string): void {
    const index = this.chatNode.matchingExamples.indexOf(example);
    if (index >= 0) {
      this.chatNode.matchingExamples.splice(index, 1);
    }
  }

  removeUtterance(utterance: Utterance): void {
    const index = this.chatNode.utterances.indexOf(utterance);
    if (index >= 0) {
      this.chatNode.utterances.splice(index, 1);
    }
  }


  onNoClick(): void {
    this.dialogRef.close();
  }
}
