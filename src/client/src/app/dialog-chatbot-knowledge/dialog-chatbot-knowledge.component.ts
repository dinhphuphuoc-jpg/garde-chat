import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {ChatbotKnowledge} from "../models/chatbot-knowledge.model";
import {ChatbotKnowledgeService} from "../service/chatbot-knowledge.service";

@Component({
  selector: 'dialog-chatbot-knowledge',
  templateUrl: './dialog-chatbot-knowledge.component.html',
  styleUrls: ['./dialog-chatbot-knowledge.component.scss']
})
export class DialogChatbotKnowledgeComponent implements OnInit {
  chatbotKnowledge: ChatbotKnowledge;
  isValidKnowledgeName: boolean = true;
  okButtonEnabled: boolean = false;
  loading: boolean = false;


  constructor(public dialogRef: MatDialogRef<DialogChatbotKnowledgeComponent>,
              private knowledgeService: ChatbotKnowledgeService,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatbotKnowledge = data.chatbotKnowledge;
    if (this.chatbotKnowledge.id) {
      this.loading = true;
      this.knowledgeService.getChatbotKnowledgeById(data.chatbotKnowledge.chatbotId, data.chatbotKnowledge.id).subscribe({
        next: (value: ChatbotKnowledge) => {
          this.chatbotKnowledge = value;
          this.loading = false;
        },
        error: (err: any) => {
          console.log(err);
          this.loading = false;
        },
        complete: () => {
        },
      });
    }

  }

  isReadOnly() {
    return false;
  }

  ngOnInit(): void {
  }

  validateKnowledgeName() {
    if (this.chatbotKnowledge.name === undefined || this.chatbotKnowledge.name.length === 0) {
      this.isValidKnowledgeName = true;
      this.okButtonEnabled = false;
    } else {
      this.isValidKnowledgeName = /^[a-zA-Z_$][a-zA-Z_$0-9]*$/.test(this.chatbotKnowledge.name);
      this.okButtonEnabled = this.isValidKnowledgeName;
    }
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  onOkClick(): void {
      this.dialogRef.close(this.chatbotKnowledge);
  }

  unixToDate(unix_timestamp?: number): Date|null {
    if (!unix_timestamp)
      return null;
    const date = new Date(unix_timestamp * 1000);
    return date;
  }

}
