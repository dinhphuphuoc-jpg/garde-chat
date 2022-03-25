import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";

@Component({
  selector: 'app-dialog-chatbot-name',
  templateUrl: './dialog-chatbot-name.component.html',
  styleUrls: ['./dialog-chatbot-name.component.scss']
})
export class DialogChatbotNameComponent {

  constructor(
      public dialogRef: MatDialogRef<DialogChatbotNameComponent>,
      @Inject(MAT_DIALOG_DATA) public data: Chatbot,
  ) {}

  onNoClick(): void {
    this.dialogRef.close();
  }
}
