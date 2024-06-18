import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {ChatNode} from "../models/chat-node.model";
import {AVATARS} from "../app.constants";

@Component({
  selector: 'app-dialog-chatbot-properties',
  templateUrl: './dialog-chatbot-properties.component.html',
  styleUrls: ['./dialog-chatbot-properties.component.scss']
})
export class DialogChatbotPropertiesComponent implements OnInit {
  chatbot: Chatbot;
  startNodeList: ChatNode[] = [];
  hideSftpPassword: boolean = true;
  avatars: string[] = AVATARS;

  constructor(public dialogRef: MatDialogRef<DialogChatbotPropertiesComponent>,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatbot = data.chatbot;
    this.startNodeList = this.chatbot.chatNodes.filter( (node: ChatNode) => node.startNode);

  }

  ngOnInit(): void {
  }

  updateStartNode(event: any) {
    this.chatbot.properties.initialSession.initialIntent = event.value;
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  addSFTPTargetServer() {
    if (!this.chatbot.properties.sftpTarget) {
      this.chatbot.properties.sftpTarget = {
        host: "",
        port: "",
        directory: "",
        username: "",
        password: "",
        sessionTimeout: 10000,
        channelTimeout: 5000,
      };
    }
  }

  removeSFTPTargetServer() {
    this.chatbot.properties.sftpTarget = undefined;
  }

}
