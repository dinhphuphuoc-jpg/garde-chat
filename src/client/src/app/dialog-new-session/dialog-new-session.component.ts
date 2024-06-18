import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {SessionRegisterModel} from "../models/session-register.model";
import {ChatNode} from "../models/chat-node.model";
import {AVATARS} from "../app.constants";
import {RegistrationDescriptor} from "../models/registration-descriptor.model";
import {FormsModule} from "@angular/forms";
import {DataSlot} from "../models/data-slot.model";

@Component({
  selector: 'dialog-new-session',
  templateUrl: './dialog-new-session.component.html',
  styleUrls: ['./dialog-new-session.component.scss']
})
export class DialogNewSessionComponent implements OnInit {
  okButtonEnabled: boolean = false;
  registrationDescriptor: RegistrationDescriptor;
  chatbot: Chatbot;
  initialIntentNodes: ChatNode [] = [];
  avatars: string[] = AVATARS;
  showInitialNodeError: boolean = false;
  showStartByError: boolean = false;
  showFinishByError: boolean = false;
  showSmsPhoneNumberError: boolean = false;
  sStartByDate: string | undefined = undefined;
  sFinishByDate: string | undefined = undefined;
  initialData: Map<string, any> = new Map<string, any>();


  constructor(public dialogRef: MatDialogRef<DialogNewSessionComponent>,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatbot = data.chatbot;
    this.registrationDescriptor = {
      chatbotId: this.chatbot.urlId,
    }

    for(let slot of this.chatbot.properties.dataSlots) {
      this.initialData.set(slot.name, '');
    }
  }


  updateValue(event:any, key:any) {
    this.initialData.set(key, event.target.value);
    this.computeIfOkayButtonShouldBeEnabled();
  }

  computeIfOkayButtonShouldBeEnabled() {
    this.clearAllErrorMessages();
    this.registrationDescriptor.initialData = this.initialData;
    if (!this.registrationDescriptor.initialIntent) {
      this.showInitialNodeError = true;
      this.okButtonEnabled = false;
    }

    //make sure the start date selected is not in the past.
    if (this.sStartByDate) {
      let startbyDate: Date = new Date(this.sStartByDate);
      if (isNaN( startbyDate.getTime() )) {
        this.showStartByError = true;
        this.okButtonEnabled = false;
      }
      else if (startbyDate < new Date()) {
        this.showStartByError = true;
        this.okButtonEnabled = false;
      } else {
        this.registrationDescriptor.startBy = startbyDate;
      }
    }

    //make sure the finishby date, if present, is in the future and past the start date (if a start date is present).
    if (this.sFinishByDate) {
      let finishByDate: Date = new Date(this.sFinishByDate);
      if (isNaN( finishByDate.getTime() )) {
        this.showFinishByError = true;
        this.okButtonEnabled = false;
      } else if (finishByDate < new Date()) {
        this.showFinishByError = true;
        this.okButtonEnabled = false;
      } else if (this.registrationDescriptor.startBy && finishByDate < this.registrationDescriptor.startBy) {
        this.okButtonEnabled = false;
        this.showFinishByError = true;
      } else {
        this.registrationDescriptor.finishBy = finishByDate;
      }
    }

    if (this.registrationDescriptor.smsPhoneNumber && !this.validatePhoneNumber(this.registrationDescriptor.smsPhoneNumber)) {
      this.okButtonEnabled = false;
      this.showSmsPhoneNumberError = true;
    }
  }

  validatePhoneNumber(phoneNumber: string) {
    //Regex pattern for 10 digit US phone number
    const pattern:RegExp = /^[0-9]{10}$/;

    if(phoneNumber.match(pattern))
      return true;
    return false;
  }

  clearAllErrorMessages() {
    this.showInitialNodeError = false;
    this.showFinishByError = false;
    this.showStartByError = false;
    this.showSmsPhoneNumberError = false;
    this.okButtonEnabled =true;
    this.registrationDescriptor.startBy = undefined;
    this.registrationDescriptor.finishBy = undefined;
  }



  ngOnInit(): void {
    this.computeInitialIntentNodes();
  }

  computeInitialIntentNodes(): void {
    this.initialIntentNodes = this.chatbot.chatNodes.filter(chatnode => chatnode.startNode === true);

  }

  updateInitialIntentNode(event: any) {
    if (this.registrationDescriptor)
      this.registrationDescriptor.initialIntent = event;
    this.computeIfOkayButtonShouldBeEnabled();
  }


  onNoClick(): void {
    this.dialogRef.close();
  }
}
