import {Component, OnInit} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {SharedMaterialModule} from '../shared-material.module';
import {MatTableDataSource, MatTableModule} from '@angular/material/table';
import {ChatbotAiAssistantService} from '../service/chatbot-ai-assistant-service';
import {AuthService} from '../service/auth-service';
import {MatDialog, MatDialogModule} from '@angular/material/dialog';
import {ActivatedRoute, Router} from '@angular/router';
import {ChatbotAiAssistant} from '../models/chatbot-ai-assistant.model';
import {ChatbotAiAssistantChatHx} from '../dialog/chatbot-ai-assistant-chat-hx/chatbot-ai-assistant-chat-hx';
import {ComposeChatbotAiAssistant} from '../dialog/compose-chatbot-ai-assistant/compose-chatbot-ai-assistant';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {MatProgressSpinnerModule} from '@angular/material/progress-spinner';
import {MatTooltipModule} from '@angular/material/tooltip';
import {NgIf} from '@angular/common';

@Component({
  selector: 'app-chatbot-ai-assistant',
  imports: [FormsModule, SharedMaterialModule, MatButtonModule, MatDialogModule, MatIconModule, MatProgressSpinnerModule, MatTableModule, MatTooltipModule],
  templateUrl: './chatbot-ai-assistant-component.html',
  styleUrl: './chatbot-ai-assistant-component.scss'
})
export class ChatbotAiAssistantComponent  implements OnInit {
  chatbotId: string = '';
  isLoading: boolean = false;
  chatbotAiAssistantList: ChatbotAiAssistant[] = [];

  tableObj={
    "displayedColumns":['name', 'enabled', 'actions'],
    "dataSource":new MatTableDataSource()
  }

  constructor(private assistantService: ChatbotAiAssistantService,
              private authService: AuthService,
              private dialog: MatDialog,
              private route: ActivatedRoute, private router: Router) {
  }

  ngOnInit(): void {
    // this.environmentApiUrl = environment.apiUrl;
    this.signInCheck();
    this.route.paramMap.subscribe((params:any) => {
      let id = params.get('chatbotId');
      this.chatbotId = id;
      this.loadChatbotAiAssistants(this.chatbotId);
    })
  }

  signInCheck() {
    let isSignedin: boolean = this.authService.isUserSignedin();

    if (!isSignedin) {
      this.router.navigateByUrl('clientsignin');
      return;
    }

  }


  tableHasDataToShow(): boolean {
    if (this.chatbotAiAssistantList.length > 0 && this.tableObj.displayedColumns.length > 0 )
      return true;
    return false;
  }


  addAssistant() {
    if (this.chatbotId) {
      let chatbotAiAssistant: ChatbotAiAssistant = this.buildAssistant(this.chatbotId);
      this.runAiAssistantDialog(chatbotAiAssistant);
    }
  }


  editAssistant(assistantId: string) {
    let chatbotAiAssistant = this.chatbotAiAssistantList.find( (aiAssistant: ChatbotAiAssistant) => aiAssistant.id === assistantId);
    if (!chatbotAiAssistant)
      return;
    this.runAiAssistantDialog(chatbotAiAssistant);
  }

  deleteAssistant(assistantId: string) {
    let assistantToDelete = this.chatbotAiAssistantList.find(assistant => assistant.id === assistantId);
    if (!assistantToDelete)
      return;

    //TODO: Here we check if the assistant being currently in use, if so, prevent the deletion

    if (confirm("Are sure you want to delete? This can't be undone.") === true) {
      this.assistantService.deleteAiAssistant(this.chatbotId, assistantToDelete).subscribe(v=> {
        this.loadChatbotAiAssistants(this.chatbotId);
      }) ;
    }
  }

  inspectAssistantChatHx(assistantId: string) {
    let chatbotAiAssistant = this.chatbotAiAssistantList.find( (aiAssistant: ChatbotAiAssistant) => aiAssistant.id === assistantId);
    if (!chatbotAiAssistant)
      return;
    this.runAssistantChatHxDialog(chatbotAiAssistant);
  }




  navigateBack() {
    this.router.navigateByUrl("/authorcanvas/" + this.chatbotId);
  }

  buildAssistant(chatbotId: string): ChatbotAiAssistant {
    let toolsMap: Map<String, String> = new Map<String, String>();

    let chatbotAiAssistant: ChatbotAiAssistant = {
      chatbotId: chatbotId,
      name: '',
      llmModel: 'gpt-4o',
      parameters: {
        temperature: 0.5,
        topP: 0.5,
        maxMessagesHx: 10
      },
      enabled: true,
    }
    return chatbotAiAssistant;
  }



  runAiAssistantDialog(chatbotAiAssistant: ChatbotAiAssistant): void {

    const dialogRef = this.dialog.open(ComposeChatbotAiAssistant, {
      data: {
        chatbotAiAssistant: chatbotAiAssistant,
      },
      width: '80%',
      disableClose: true,
    });

    dialogRef.afterClosed().subscribe((knowledge: ChatbotAiAssistant) => {
      if (knowledge) {
        if (!knowledge.id) {
          this.createChatbotAiAssistant(knowledge)
        } else {
          this.updateChatbotAiAssistant(knowledge);
        }

      }

    });
  }

  runAssistantChatHxDialog(chatbotAiAssistant: ChatbotAiAssistant): void {
    const dialogRef = this.dialog.open(ChatbotAiAssistantChatHx, {
      data: {
        chatbotAiAssistant: chatbotAiAssistant,
      },
      width: '80%',
      disableClose: true,
    });

    dialogRef.afterClosed().subscribe((knowledge: ChatbotAiAssistant) => {
      if (knowledge) {
        if (!knowledge.id) {
          this.createChatbotAiAssistant(knowledge)
        } else {
          this.updateChatbotAiAssistant(knowledge);
        }
      }
    });
  }


  createChatbotAiAssistant(chatbotAiAssistant: ChatbotAiAssistant): void {
    this.assistantService.createAiAssistant(this.chatbotId, chatbotAiAssistant).subscribe(
      {
        next: (v: any) => {
          console.log("Ai Assistant Created");
          this.loadChatbotAiAssistants(this.chatbotId);
        },
        error: (e: any) => {
          alert('Error: ' + e.error);
        },
        complete: () => {/*do nothing*/
        }
      }
    );
  }

  updateChatbotAiAssistant(chatbotAiAssistant: ChatbotAiAssistant): void {
    this.assistantService.updateAiAssistant(this.chatbotId, chatbotAiAssistant).subscribe(
      {
        next: (v: any) => {
          console.log("Ai Assistant Updated");
          this.loadChatbotAiAssistants(this.chatbotId);
        },
        error: (e: any) => {
          alert('Error: ' + e.error);
        },
        complete: () => {/*do nothing*/
        }
      }
    );
  }


  deleteChatbotAssistant(chatbotAiAssistant: ChatbotAiAssistant): void {
    //TODO: IMPLEMENT THIS
  }


  loadChatbotAiAssistants(chatbotId: string) {
    this.isLoading = true;
    this.assistantService.getChatbotAiAssistant(chatbotId).subscribe(
      {
        next: (value: any) => {
          this.isLoading = false;
          this.chatbotAiAssistantList = value;


          // for (let key of Object.keys(this.chatbotMediaList[0])) {
          //     // @ts-ignore
          //     this.keysOfDataArray.push(key);
          // }

          // @ts-ignore
          this.tableObj.dataSource = new MatTableDataSource(this.chatbotAiAssistantList);


        },
        error: (e: Error) => {
          console.log('Error happened here. ', e);
        },
        complete: () => {/*do nothing*/
        }
      }
    );
  }
}
