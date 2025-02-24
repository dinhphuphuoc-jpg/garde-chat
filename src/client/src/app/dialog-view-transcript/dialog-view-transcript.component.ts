import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {MessageContent} from "../widget-element/chat-widget/chat-widget.component";
import {Chatbot} from "../models/chatbot.model";
import {ChatbotSessionDataService} from "../service/chatbot-session-data.service";
import {ChatbotSessionDescriptor} from "../models/chatbot-session-descriptor.model";

@Component({
  selector: 'dialog-new-session',
  templateUrl: './dialog-view-transcript.component.html',
  styleUrls: ['./dialog-view-transcript.component.scss']
})
export class DialogViewTranscriptComponent implements OnInit {
  chatbotSession: ChatbotSessionDescriptor | null = null;
  sessionId: string | null = null;
  chatbot: Chatbot | null = null;


  constructor(public dialogRef: MatDialogRef<DialogViewTranscriptComponent>,
              public chatbotSessionService: ChatbotSessionDataService,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.sessionId = data.sessionId;
    this.chatbot = data.chatbot;
    // this.messages = JSON.parse(this.chatbotSession.transcript_json).entries;
  }

  getStringDateFromMillis(millis: number): string {
    const date = new Date(millis);
    return date.toLocaleString();
  }

  ngOnInit(): void {
    this.retrieveChatbotSession();
  }

  retrieveChatbotSession() {
    if (this.chatbot && this.chatbot.properties.createSessionSecret && this.sessionId) {
      this.chatbotSessionService.getChatbotSession(this.chatbot.urlId, this.chatbot.properties.createSessionSecret, this.sessionId).subscribe({
        next: (value: any) => {
          this.chatbotSession = value;//JSON.parse(value);
        },
        error: (err: any) => {
          let errorMessage: string = 'Error loading the chatbot Session';
          if (err.headers.get('chatbot-error-message')) {
            errorMessage = err.headers.get('chatbot-error-message');
          }
          alert(errorMessage);
        },
        complete: () => {},
      });
    } else if (this.chatbot && !!!this.chatbot.properties.createSessionSecret) {
      alert("Chatbot session secret not defined. Unable to retrieve conversation transcript");
      this.dialogRef.close();
    }
  }
}
