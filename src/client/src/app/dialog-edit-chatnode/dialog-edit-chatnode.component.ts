import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {ChatNode} from "../models/chat-node.model";
import {COMMA, ENTER} from "@angular/cdk/keycodes";
import {MatChipInputEvent} from "@angular/material/chips";
import {Utterance} from "../models/utterance.model";

@Component({
  selector: 'app-dialog-edit-chatnode',
  templateUrl: './dialog-edit-chatnode.component.html',
  styleUrls: ['./dialog-edit-chatnode.component.scss']
})
export class DialogEditChatnodeComponent implements OnInit {
  addOnBlur:boolean = true;
  readonly separatorKeysCodes = [ENTER] as const;

  constructor(
      public dialogRef: MatDialogRef<DialogEditChatnodeComponent>,
      @Inject(MAT_DIALOG_DATA) public data: ChatNode,
  ) {
    // this.data.addMatchingExample = ChatNode.prototype.addMatchingExample;
    // this.data.addText = ChatNode.prototype.addText;
  }

  ngOnInit() {

  }

  addExample(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();
    if (value) {
      this.data.addMatchingExample(value);
    }
    event.chipInput!.clear();
  }

  addUtterance(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();

    if (value) {
      this.data.addText(value);
    }
    event.chipInput!.clear();
  }



  removeExample(example: string): void {
    const index = this.data.matchingExamples.indexOf(example);
    if (index >= 0) {
      this.data.matchingExamples.splice(index, 1);
    }
  }

  removeUtterance(utterance: Utterance): void {
    const index = this.data.utterances.indexOf(utterance);
    if (index >= 0) {
      this.data.utterances.splice(index, 1);
    }
  }


  onNoClick(): void {
    this.dialogRef.close();
  }
}
