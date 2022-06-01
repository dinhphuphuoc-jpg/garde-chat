import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {ChatNode} from "../models/chat-node.model";
import {COMMA, ENTER} from "@angular/cdk/keycodes";
import {MatChipInputEvent} from "@angular/material/chips";
import {Utterance} from "../models/utterance.model";
import {DataSlot} from "../models/data-slot.model";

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
  // selectedDataSlotPreCondition: string = 'None';

  constructor(
      public dialogRef: MatDialogRef<DialogEditChatnodeComponent>,
      @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatNode = data.chatNode;
    this.dataSlots = data.dataSlots;
    this.dataSlotsOptionsArray = [];
    this.dataSlotsOptionsArray.push("None");
    this.dataSlots.forEach( dataSlot => this.dataSlotsOptionsArray.push(dataSlot.name) );
    // if (this.chatNode.dataSlotPreCondition)
      // this.selectedDataSlotPreCondition = this.chatNode.dataSlotPreCondition;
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

  addExample(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();
    if (value) {
      this.chatNode.addMatchingExample(value);
    }
    event.chipInput!.clear();
  }

  addUtterance(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();

    if (value) {
      this.chatNode.addText(value);
    }
    event.chipInput!.clear();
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
