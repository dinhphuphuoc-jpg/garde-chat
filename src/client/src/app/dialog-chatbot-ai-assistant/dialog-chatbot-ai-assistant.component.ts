import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {ChatbotAiAssistant} from "../models/chatbot-ai-assistant.model";
import {ChatbotAiAssistantService} from "../service/chatbot-ai-assistant.service";
import {ChatbotKnowledgeService} from "../service/chatbot-knowledge.service";
import {ChatbotKnowledge} from "../models/chatbot-knowledge.model";

@Component({
  selector: 'dialog-chatbot-ai-assistant',
  templateUrl: './dialog-chatbot-ai-assistant.component.html',
  styleUrls: ['./dialog-chatbot-ai-assistant.component.scss']
})
export class DialogChatbotAiAssistantComponent implements OnInit {
  chatbotAiAssistant: ChatbotAiAssistant;
  tempType: string = '';
  tempIndex: number = -1;
  isValidAiAssistantName: boolean = true;
  isNameProvided: boolean = false;
  loading: boolean = false;
  supportedModelsMap: Map<string, string> = new Map();
  public knowledgeList: ChatbotKnowledge[] = [];


  constructor(public dialogRef: MatDialogRef<DialogChatbotAiAssistantComponent>,
              private aiAssistantService: ChatbotAiAssistantService,
              private chatbotKnowledgeService: ChatbotKnowledgeService,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatbotAiAssistant = data.chatbotAiAssistant;
    this.initSupportedModelsMap();
    this.initKnowledgeFiles();
    if (this.chatbotAiAssistant.id) {
      this.loading = true;
      this.aiAssistantService.getChatbotAiAssistantById(data.chatbotAiAssistant.chatbotId, data.chatbotAiAssistant.id).subscribe({
        next: (value: ChatbotAiAssistant) => {
          this.chatbotAiAssistant = value;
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

  isKnowledgeFileSelected(knowledgeReferenceId: string|undefined): boolean {
    if (!knowledgeReferenceId) return false;
    return !!this.chatbotAiAssistant.knowledgeReferenceIds?.find( referenceId => referenceId === knowledgeReferenceId )
  }


  initSupportedModelsMap(){
    this.supportedModelsMap  = new Map([
      ["gpt-4-1106-preview", "GPT4 Turbo"],
      ["gpt-3.5-turbo-1106", "GPT3 Turbo"],
    ]);
  }

  initKnowledgeFiles() {
    this.chatbotKnowledgeService.getChatbotKnowledge(this.chatbotAiAssistant.chatbotId).subscribe({
      next:(chatbotKnowledgeList: ChatbotKnowledge[]) => {
        this.knowledgeList = chatbotKnowledgeList;
      },
      error:(err: any) => {
        console.log(err);
      },
      complete: () => {
      }
    });
  }

  toggleSelectedColumn(knowledgeReferenceId: string |undefined) {
    if (!knowledgeReferenceId) return;
    if (!this.chatbotAiAssistant.knowledgeReferenceIds) {
      this.chatbotAiAssistant.knowledgeReferenceIds = [];
    }
    if (this.isKnowledgeFileSelected(knowledgeReferenceId)) {
      // @ts-ignore
      let indexToBeRemoved = this.chatbotAiAssistant.knowledgeReferenceIds.indexOf(knowledgeReferenceId);
      this.chatbotAiAssistant.knowledgeReferenceIds.splice(indexToBeRemoved, 1);
    } else {
      // @ts-ignore
      this.chatbotAiAssistant.knowledgeReferenceIds.push(knowledgeReferenceId);
    }
  }


  isReadOnly(): boolean {
    if (this.loading) { return true;}
    return false;
  }

  ngOnInit(): void {
  }

  validateAiAssistantName(): void {
    if (this.chatbotAiAssistant.openaiName === undefined || this.chatbotAiAssistant.openaiName.length === 0) {
      this.isValidAiAssistantName = true;
      this.isNameProvided = false;
    } else {
      this.isValidAiAssistantName = /^[a-zA-Z_$][a-zA-Z_$0-9]*$/.test(this.chatbotAiAssistant.openaiName);
      this.isNameProvided = this.isValidAiAssistantName;
    }
  }

  showOkButton(): boolean {
    if (this.isValidAiAssistantName && this.isNameProvided)
      return true;
    return false;
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  onOkClick(): void {
    this.dialogRef.close(this.chatbotAiAssistant);
  }

  unixToDate(unix_timestamp?: number): Date|null {
    if (!unix_timestamp)
      return null;
    const date = new Date(unix_timestamp * 1000);
    return date;
  }

}