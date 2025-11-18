import {Component, Inject} from '@angular/core';
import {SharedMaterialModule} from '../../shared-material.module';
import {FormsModule} from '@angular/forms';
import {ChatbotSessionDescriptor} from '../../models/chatbot-session-descriptor.model';
import {Chatbot} from '../../models/chatbot.model';
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {ChatbotSessionDataService} from '../../service/chatbot-session-data-service';
import {DatePipe, NgClass} from '@angular/common';
import {MarkdownModule} from 'ngx-markdown';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';

@Component({
  selector: 'app-view-transcript',
  imports: [SharedMaterialModule, FormsModule, DatePipe, MarkdownModule, MatButtonModule, MatDialogModule, MatFormFieldModule, NgClass],
  templateUrl: './view-transcript.html',
  styleUrl: './view-transcript.scss'
})
export class ViewTranscript {
  chatbotSession: ChatbotSessionDescriptor | null = null;
  sessionId: string | null = null;
  chatbot: Chatbot | null = null;

  constructor(public dialogRef: MatDialogRef<ViewTranscript>,
              public chatbotSessionService: ChatbotSessionDataService,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.sessionId = data.sessionId;
    this.chatbot = data.chatbot;
  }

  getStringDateFromMillis(millis: number): string {
    const date = new Date(millis);
    return date.toLocaleString();
  }


  downloadSessionCsv() {
    if (!this.chatbot || !this.sessionId) {
      alert('Error: Session information not available for download');
      return;
    }
      this.chatbotSessionService.downloadSessionCsv(this.chatbot, this.sessionId);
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
