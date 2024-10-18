import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {RedcapSessionCardinalityType} from "../models/redcap-account.model";

@Component({
  selector: 'app-dialog-edit-bot',
  templateUrl: './dialog-edit-bot.component.html',
  styleUrls: ['./dialog-edit-bot.component.scss']
})
export class DialogEditBotComponent implements OnInit {
  public bot: Chatbot;
  public botOpenAiApiKey:string | null = null;
  public cardinalityTypes: RedcapSessionCardinalityType[] = ['UNIQUE', 'UNIQUE_ACTIVE', 'MULTIPLE'];

  constructor(
      public dialogRef: MatDialogRef<DialogEditBotComponent>,
      @Inject(MAT_DIALOG_DATA) private data: Chatbot,
  ) {
    this.bot = data;
    if (this.bot.twilioAccount == null) {
      this.bot.twilioAccount = {authToken: '', accountSid: '', phoneNumber: ''};
    }
    if (this.bot.redcapAccount == null) {
      this.bot.redcapAccount = {serverUrl: '', apiToken: '' , sessionCardinalityType: 'UNIQUE_ACTIVE'};
    }
  }

  ngOnInit(): void {
  }

  canClickOk(): boolean {
    if (this.bot.title.trim().length === 0 || this.bot.urlId.trim().length ===0 ) return false;
    return true;
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  setOpenAiApiKey() {
    if (this.botOpenAiApiKey && this.botOpenAiApiKey.length > 0) {
      this.bot.openAiApiKey = this.botOpenAiApiKey;
    }
  }

  getCardinalityTooltip(item: RedcapSessionCardinalityType): string {
    switch (item) {
      case 'UNIQUE':
        return 'UNIQUE: There will be only one session of the chatbot per REDCap recordId. The chatbot will not allow duplicated sessions.';
      case 'UNIQUE_ACTIVE':
        return 'UNIQUE_ACTIVE: There will be only one active session per REDCap recordId. The chatbot will only create a new session when the existing chatbot session is CLOSED.';
      case 'MULTIPLE':
        return 'MULTIPLE: The chatbot will create a new session, everytime the user launches the chatbot. By doing so, any previous sessions associated with that recordId will be closed by the system.';
      default:
        return '';
    }
  }
}
