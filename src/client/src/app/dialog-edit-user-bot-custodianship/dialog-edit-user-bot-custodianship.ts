import {Component, Inject, OnInit} from '@angular/core';
import {UserDescriptor} from "../models/user-descriptor.model";
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {ChatbotService} from "../service/chatbot.service";

@Component({
  selector: 'app-dialog-edit-user-bot-custodianship',
  templateUrl: './dialog-edit-user-bot-custodianship.component.html',
  styleUrls: ['./dialog-edit-user-bot-custodianship.scss']
})
export class DialogEditUserBotCustodianship implements OnInit {

  public user: UserDescriptor;
  public chatbots: Chatbot[] = [];


  constructor(
      public dialogRef: MatDialogRef<DialogEditUserBotCustodianship>,
      @Inject(MAT_DIALOG_DATA) private data: UserDescriptor,
      private chatbotService: ChatbotService

  ) {
    this.user = data;
  }

  ngOnInit(): void {
     this.populateChatbots();
  }

  populateChatbots() {
    this.chatbotService.getBots().subscribe(
        {
          next: (v: any) => {
            this.chatbots = v;
            this.synchUserChatbotCustodianship();
          },
          error: (e: Error) => {
            alert('Error retrieving chatbots');
          },
          complete: () => {/*do nothing*/}
        }
    );
  }

  synchUserChatbotCustodianship() {
    // this.chatbots.forEach(cb => {
    //
    // });
  }

  isUserCustodian(chatbotId: string|undefined): boolean {
    if (!!!this.user.chatbotCustodianSet || !!!chatbotId) {
      return false;
    }
    let isCustodian: boolean = this.user.chatbotCustodianSet.find( custodianEntry => custodianEntry === chatbotId) ? true : false;
    return isCustodian;
  }

  toogleCustodianshipClick(chatbotId: string|undefined) {
    if (!!!chatbotId) {
      return;
    }

    if (!!!this.user.chatbotCustodianSet) {
      this.user.chatbotCustodianSet = [];
    }

    let currentCustodianIndex: number = this.user.chatbotCustodianSet.indexOf(chatbotId);

    if (currentCustodianIndex < 0) {
      //add the custodianship
      this.user.chatbotCustodianSet.push(chatbotId);
    } else {
      //remove the custodianship
      this.user.chatbotCustodianSet.splice(currentCustodianIndex, 1);
    }

  }


  onOkClick(): void {
  }

  onNoClick(): void {
    this.dialogRef.close();
  }
}
