import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {ChatbotService} from "../service/chatbot.service";
import {ChatbotSessionDataService} from "../service/chatbot-session-data.service";

@Component({
  selector: 'dialog-view-data-slots',
  templateUrl: './dialog-view-data-slots.component.html',
  styleUrls: ['./dialog-view-data-slots.component.scss']
})
export class DialogViewDataSlotsComponent implements OnInit {
  chatbotSession: any;
  dataSlots: any;


  constructor(public dialogRef: MatDialogRef<DialogViewDataSlotsComponent>,
              @Inject(MAT_DIALOG_DATA) public data: any) {
    this.chatbotSession = data.chatbotSession;

    this.dataSlots = JSON.parse(this.chatbotSession.data_slots_json);
  }


  ngOnInit(): void {
  }
}
