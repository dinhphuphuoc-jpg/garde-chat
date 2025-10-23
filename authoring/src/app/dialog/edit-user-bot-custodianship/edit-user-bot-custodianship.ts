import {Component, Inject} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MAT_DIALOG_DATA, MatDialogClose, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {NgForOf} from '@angular/common';
import {SharedMaterialModule} from '../../shared-material.module';
import {UserDescriptor} from '../../models/user-descriptor.model';
import {Chatbot} from '../../models/chatbot.model';
import {ChatbotService} from '../../service/chatbot-service';

@Component({
  selector: 'app-edit-user-bot-custodianship',
  imports: [
    FormsModule,
    SharedMaterialModule,
    MatDialogClose
  ],
  templateUrl: './edit-user-bot-custodianship.html',
  styleUrl: './edit-user-bot-custodianship.scss'
})
export class EditUserBotCustodianship {

  public user: UserDescriptor;
  public chatbots: Chatbot[] = [];


  constructor(
    public dialogRef: MatDialogRef<EditUserBotCustodianship>,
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
