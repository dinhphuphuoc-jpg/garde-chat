import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {ChatNode} from "../models/chat-node.model";
import {AVATARS} from "../app.constants";
import {RegistrationDescriptor} from "../models/registration-descriptor.model";
import {MatSnackBar} from "@angular/material/snack-bar";
import {DataType} from "../models/data-slot.model";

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
  baseUrl: string;


  constructor(public dialogRef: MatDialogRef<DialogNewSessionComponent>,
              private snackBar: MatSnackBar,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatbot = data.chatbot;
    this.registrationDescriptor = {
      chatbotId: this.chatbot.urlId,
    }

    this.baseUrl = location.protocol + '//' + location.host

    for(let slot of this.chatbot.properties.dataSlots) {
      this.initialData.set(slot.name, '');
    }
  }

  anonymousSessionUrl() : string {
    let anonymousSessionUrl: string = this.baseUrl;

    anonymousSessionUrl += "/ubot/chatapp/chatbot-" + this.chatbot.urlId;

    let parametersMap: Map<string, any> = new Map<string, any>();

    if (this.registrationDescriptor.initialIntent)
      parametersMap.set("initialIntent", this.registrationDescriptor.initialIntent);
    if (this.registrationDescriptor.profile)
      parametersMap.set("profile", this.registrationDescriptor.profile);
    if (this.registrationDescriptor.persistViaSftpWhenClosed)
      parametersMap.set("persistSftp", this.registrationDescriptor.persistViaSftpWhenClosed);
    if (this.registrationDescriptor.initialData) {
      if (this.registrationDescriptor.initialData instanceof Map) {
        let initDataMap: Map<string, any> = this.registrationDescriptor.initialData;
        initDataMap.forEach((initialDataValue, initialDataKey) => {
          if (typeof initialDataValue === 'string' && initialDataValue !== null && initialDataValue !== undefined && initialDataValue !== '' && initialDataValue.trim() !=='' ) {
            parametersMap.set(initialDataKey, initialDataValue.trim());
          }
        })
      }
    }

    //check if the parametersMap is not empty
    if (parametersMap.size > 0) {


      const output = Array.from(parametersMap)
          .map(([key, value]) => `${encodeURIComponent(key)}=${encodeURIComponent(value)}`)
          .join('&');
      anonymousSessionUrl += "?" + output;
    }

    return anonymousSessionUrl;

  }

  notifiyCopyToClipboard(): void {
    this.snackBar.open("Copied to clipboard!", 'Close', {duration: 3000});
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
