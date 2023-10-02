import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Language} from "../models/language.model";
import {ChatbotService} from "../service/chatbot.service";
import {AuthoringUtilsService} from "../service/authoring-utils.service";
import {ChatbotLlm, LlmType} from "../models/chatbot-llm.model";
import {ChatGptCompletionMessage} from "../models/chat-gpt-completion-message.model";
import {ChatbotKnowledgeService} from "../service/chatbot-knowledge.service";
import {ChatbotKnowledge} from "../models/chatbot-knowledge.model";

@Component({
  selector: 'dialog-chatbot-llm',
  templateUrl: './dialog-chatbot-llm.component.html',
  styleUrls: ['./dialog-chatbot-llm.component.scss']
})
export class DialogChatbotLlmComponent implements OnInit {
  chatbotLlm: ChatbotLlm;
  tempType: string = '';
  tempIndex: number = -1;
  public supportedLanguages: Language[] = [];
  public knowledgeModels: ChatbotKnowledge[] = [];
  isValidLlmName: boolean = true;
  okButtonEnabled: boolean = false;
  public llmSupportedTypes: LlmType[] = ["CHATGPT", "CHATGPT_LEGACY", "LOCAL_KNOWLEDGE"];

  public chatGptModels: string[] = [
    "gpt-4",
    "gpt-4-0613",
    "gpt-4-32k",
    "gpt-4-32k-0613",
    "gpt-3.5-turbo",
    "gpt-3.5-turbo-0613",
    "gpt-3.5-turbo-16k",
    "gpt-3.5-turbo-16k-0613"
  ];

  public chatGptFineModels: string[] = [
    "ada",
    "babbage",
    "curie",
    "davinci"
  ];


  public chatGptRoles: string[] = [
    "system",
    "user",
    "assistant",
    "function",
  ];



  constructor(public dialogRef: MatDialogRef<DialogChatbotLlmComponent>,
              private chatbotService: ChatbotService,
              private chatbotKnowledgeService: ChatbotKnowledgeService,
              private authoringUtilsService: AuthoringUtilsService,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatbotLlm = data.chatbotLlm;
    if (!this.chatbotLlm.chatGptCompletion) {
      this.chatbotLlm.chatGptCompletion = {
        messages: [],
      };
    }

    if (!this.chatbotLlm.chatGptCompletionLegacy) {
      this.chatbotLlm.chatGptCompletionLegacy = {
        best_of: 0,
        // logit_bias: []
      };
    }
  }

  ngOnInit(): void {
    this.chatbotService.getSupportedLanguages().subscribe({
      next: (value: Language[]) => {
        this.supportedLanguages = value;
      },
      error: (err: any) => {},
      complete: () => {},
    });

    this.chatbotKnowledgeService.getChatbotKnowledge(this.chatbotLlm.chatbotId).subscribe({
      next: (value: ChatbotKnowledge[]) => {
        this.knowledgeModels = value;
      },
      error: (err: any) => {},
      complete: () => {},
    });

  }



  validateLlmName() {
    if (this.chatbotLlm.name === undefined || this.chatbotLlm.name.length === 0) {
      this.isValidLlmName = true;
      this.okButtonEnabled = false;
    } else {
      this.isValidLlmName = /^[a-zA-Z_$][a-zA-Z_$0-9]*$/.test(this.chatbotLlm.name);
      this.okButtonEnabled = this.isValidLlmName;
    }
  }

  addPromptMessage() {
    this.chatbotLlm.chatGptCompletion?.messages?.push(new ChatGptCompletionMessage());
  }

  removePromptMessage(index:number){
    this.chatbotLlm.chatGptCompletion?.messages?.splice(index, 1);
  }


  onNoClick(): void {
    this.dialogRef.close();
  }
}
