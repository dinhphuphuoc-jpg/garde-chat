import {Component, Inject, OnInit} from '@angular/core';
import {SharedMaterialModule} from '../../shared-material.module';
import {FormsModule} from '@angular/forms';
import {Chatbot} from '../../models/chatbot.model';
import {ChatNode} from '../../models/chat-node.model';
import {AVATARS} from '../../app.constants';
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {MatSlider, MatSliderModule, MatSliderThumb} from '@angular/material/slider';

@Component({
  selector: 'app-chatbot-properties',
  imports: [SharedMaterialModule, FormsModule, MatSliderThumb, MatSlider, MatSliderModule],
  templateUrl: './chatbot-properties.html',
  styleUrl: './chatbot-properties.scss'
})
export class ChatbotProperties implements OnInit {
  chatbot: Chatbot;
  startNodeList: ChatNode[] = [];
  hideSftpPassword: boolean = true;
  avatars: string[] = AVATARS;

  constructor(public dialogRef: MatDialogRef<ChatbotProperties>,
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

  get sessionLoggingEnabled(): boolean {
    return !!this.chatbot.properties.loggingConfig?.sessionLaunchIpAddress;
  }

  set sessionLoggingEnabled(value: boolean) {
    if (!this.chatbot.properties.loggingConfig) {
      this.chatbot.properties.loggingConfig = {
        sessionLaunchIpAddress: false
      };
    }
    this.chatbot.properties.loggingConfig.sessionLaunchIpAddress = value;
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
