import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";

@Component({
  selector: 'app-dialog-edit-bot',
  templateUrl: './dialog-edit-bot.component.html',
  styleUrls: ['./dialog-edit-bot.component.scss']
})
export class DialogEditBotComponent implements OnInit {
  public bot: Chatbot;
  public botContent:string | null = null;
  public botOpenAiApiKey:string | null = null;

  constructor(
      public dialogRef: MatDialogRef<DialogEditBotComponent>,
      @Inject(MAT_DIALOG_DATA) private data: Chatbot,
  ) {
    this.bot = data;
  }

  ngOnInit(): void {
  }

  canClickOk(): boolean {
    if (this.bot.title.trim().length === 0 || this.bot.rasaServerUrl.trim().length ===0 || this.bot.urlId.trim().length ===0 ) return false;
    return true;
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  setBotContent() {
    if (this.botContent && this.botContent.length > 0) {
      this.bot.content = this.botContent;
    }
  }

  setOpenAiApiKey() {
    if (this.botOpenAiApiKey && this.botOpenAiApiKey.length > 0) {
      this.bot.openAiApiKey = this.botOpenAiApiKey;
    }
  }
}
