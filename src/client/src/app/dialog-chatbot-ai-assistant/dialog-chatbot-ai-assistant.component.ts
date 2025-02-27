import {AfterViewChecked, Component, ElementRef, Inject, OnInit, ViewChild} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {ChatbotAiAssistant} from "../models/chatbot-ai-assistant.model";
import {ChatbotAiAssistantService} from "../service/chatbot-ai-assistant.service";
import {ChatbotKnowledgeService} from "../service/chatbot-knowledge.service";
import {ChatbotKnowledge} from "../models/chatbot-knowledge.model";
import {LlmModelsService} from "../service/llm-models.service";
import {LlmModelDescriptor} from "../models/llm-model-descriptor.model";
import {UUID} from "angular2-uuid";

@Component({
  selector: 'dialog-chatbot-ai-assistant',
  templateUrl: './dialog-chatbot-ai-assistant.component.html',
  styleUrls: ['./dialog-chatbot-ai-assistant.component.scss']
})
export class DialogChatbotAiAssistantComponent implements OnInit, AfterViewChecked {
  chatbotAiAssistant: ChatbotAiAssistant;
  tempType: string = '';
  tempIndex: number = -1;
  isValidAiAssistantName: boolean = true;
  isNameProvided: boolean = false;
  loading: boolean = false;
  supportedModelsMap: Map<string, string> = new Map();
  public knowledgeList: ChatbotKnowledge[] = [];
  conversation: { sender: string, message: string, responseTime: string }[] = []; // Stores the conversation history
  userInput: string = ''; // Holds the user's current message
  testChatSessionId: string = '';
  isUserManuallyScrolling: boolean = false;
  sendEnabled: boolean = true;

  @ViewChild('history') private historyContainer!: ElementRef;


  constructor(public dialogRef: MatDialogRef<DialogChatbotAiAssistantComponent>,
              private aiAssistantService: ChatbotAiAssistantService,
              private llmModelsService: LlmModelsService,
              private chatbotKnowledgeService: ChatbotKnowledgeService,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatbotAiAssistant = data.chatbotAiAssistant;
    this.initSupportedModelsMap();
    this.initKnowledgeFiles();
    this.testChatSessionId = 'test-'+UUID.UUID();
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

  ngAfterViewChecked() {
    this.scrollToBottom();
  }

  public scrollToBottom(): void {
    if (this.isUserManuallyScrolling) return;
    try {
      this.historyContainer.nativeElement.scrollTop = this.historyContainer.nativeElement.scrollHeight;
    } catch (err) {
      // console.error('Scroll to bottom failed!', err);
    }
  }

  sendMessage() {
    if (this.userInput.trim() === '') return;

    this.isUserManuallyScrolling = false;
    this.sendEnabled = false;
    // Add user's message to conversation
    this.conversation.push({ sender: 'User', message: this.userInput, responseTime: ''});

    let aiTestRequest = {
      model: this.chatbotAiAssistant.llmModel,
      instructions: this.chatbotAiAssistant.instructions,
      knowledgeFiles: this.chatbotAiAssistant.knowledgeReferenceIds,
      userMessage: this.userInput,
      sessionId: this.testChatSessionId,
      temperature: this.chatbotAiAssistant.parameters.temperature,
      topP: this.chatbotAiAssistant.parameters.topP,
      maxMessagesHx: this.chatbotAiAssistant.parameters.maxMessagesHx,
    }

    this.userInput = '';
    this.aiAssistantService.testAiAssistant(this.chatbotAiAssistant.chatbotId, aiTestRequest).subscribe({

      next: (value: any) => {
        const systemResponse = value.response;
        const responseTimeMillis:number = value.responseTimeMillis;
        const responseTime:string = this.formatTimeDuration(responseTimeMillis);
        //transform millis

        this.conversation.push({ sender: 'System', message: systemResponse, responseTime: responseTime });
        this.sendEnabled = true;
      },
      error: (err: any) => {
        this.userInput = '';
        this.sendEnabled = true;
        console.log(err);
      },
      complete: () => {
        this.sendEnabled = true;
      },
    });



    // Clear the text input

  }

  formatTimeDuration(milliseconds: number): string {
    // Calculate hours, minutes, and seconds
    const hours = Math.floor(milliseconds / (1000 * 60 * 60));
    const minutes = Math.floor((milliseconds % (1000 * 60 * 60)) / (1000 * 60));
    const seconds = Math.floor((milliseconds % (1000 * 60)) / 1000);


    // Construct the formatted string, omitting 0s
    const parts: string[] = [];
    if (hours > 0) parts.push(`${hours}h`);
    if (minutes > 0) parts.push(`${minutes}m`);
    if (seconds > 0) parts.push(`${seconds}s`);

    return parts.length > 0 ? parts.join(':') : '0s';
  }


  clearMessages() {
    // Generate a new UUID.
    this.testChatSessionId = 'test-'+UUID.UUID();
    this.conversation = [];
  }


  isKnowledgeFileSelected(knowledgeReferenceId: string|undefined): boolean {
    if (!knowledgeReferenceId) return false;
    return !!this.chatbotAiAssistant.knowledgeReferenceIds?.find( referenceId => referenceId === knowledgeReferenceId )
  }


  initSupportedModelsMap(){

    this.llmModelsService.getAll().subscribe({

      next: (value: any) => {
        this.supportedModelsMap  = new Map([
          ["openai-gpt-4o", "GPT-4o"],
          ["openai-gpt-4o-mini", "GPT-4o Mini"],
          // ["gpt-3.5-turbo-1106", "GPT3 Turbo"],
        ]);

        let modelDescriptorList = value.models;


        modelDescriptorList.forEach( (modelDescriptor: LlmModelDescriptor) => {
          this.supportedModelsMap.set(modelDescriptor.model, modelDescriptor.name);
        });
      },
      error: (err: any) => {
        console.log(err);
      },
      complete: () => {}
    })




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
    this.validateAiAssistantName()
  }


  isReadOnly(): boolean {
    if (this.loading) { return true;}
    return false;
  }

  ngOnInit(): void {
  }

  validateAiAssistantName(): void {
    if (this.chatbotAiAssistant.name === undefined || this.chatbotAiAssistant.name.length === 0) {
      this.isValidAiAssistantName = true;
      this.isNameProvided = false;
    } else {
      this.isValidAiAssistantName = /^[a-zA-Z_$][a-zA-Z_$0-9]*$/.test(this.chatbotAiAssistant.name);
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