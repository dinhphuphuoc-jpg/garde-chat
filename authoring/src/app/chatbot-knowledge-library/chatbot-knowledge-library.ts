import {Component, OnInit} from '@angular/core';
import {ChatbotKnowledge} from '../models/chatbot-knowledge.model';
import {MatTableDataSource} from '@angular/material/table';
import {ChatbotKnowledgeService} from '../service/chatbot-knowledge-service';
import {SharedMaterialModule} from '../shared-material.module';
import {FormsModule} from '@angular/forms';
import {AuthService} from '../service/auth-service';
import {MatDialog} from '@angular/material/dialog';
import {ActivatedRoute, Router} from '@angular/router';
import {LiveKnowledgeProperties} from '../models/live-knowledge-properties.model';
import {ChatbotKnowledgeComponent} from '../dialog/chatbot-knowledge-component/chatbot-knowledge-component';

@Component({
  selector: 'app-chatbot-knowledge-library',
  imports: [SharedMaterialModule, FormsModule],
  templateUrl: './chatbot-knowledge-library.html',
  styleUrl: './chatbot-knowledge-library.scss'
})
export class ChatbotKnowledgeLibrary  implements OnInit {
  chatbotId: string = '';
  isLoading: boolean = false;
  chatbotKnowledgeList: ChatbotKnowledge[] = [];

  tableObj={
    "displayedColumns":['name', 'knowledgeType', 'contentSearchType', 'actions'],
    "dataSource":new MatTableDataSource()
  }

  constructor(private knowledgeService: ChatbotKnowledgeService,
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
      this.loadChatbotKnowledge(this.chatbotId);
    })
  }

  signInCheck() {
    let isSignedin: boolean = this.authService.isUserSignedin();

    if (!isSignedin) {
      this.router.navigateByUrl('clientsignin');
      return;
    }

  }




  addKnowledge() {
    if (this.chatbotId) {
      let chatbotKnowledge: ChatbotKnowledge = this.buildKnowledge(this.chatbotId);
      this.runKnowledgeDialog(chatbotKnowledge);
    }
  }


  editKnowledge(knowledgeId: string) {
    let chatbotKnowledge = this.chatbotKnowledgeList.find(knowledge => knowledge.id === knowledgeId);
    if (!chatbotKnowledge)
      return;
    this.runKnowledgeDialog(chatbotKnowledge);
  }

  deleteKnowledge(knowledgeName: string) {
    let chatbotKnowledge = this.chatbotKnowledgeList.find(knowledge => knowledge.name === knowledgeName);
    if (!chatbotKnowledge)
      return;

    //TODO: Here we check if the Knowledge is being currently in use, if so, prevent the deletion

    if (confirm("Are sure you want to delete? This can't be undone.") === true) {
      this.knowledgeService.deleteKnowledge(this.chatbotId, chatbotKnowledge).subscribe(v=> {
        this.loadChatbotKnowledge(this.chatbotId);
      }) ;
    }
  }

  navigateBack() {
    this.router.navigateByUrl("/authorcanvas/" + this.chatbotId);
  }

  buildKnowledge(chatbotId: string): ChatbotKnowledge {
    let liveKnowledgeProperties: LiveKnowledgeProperties = {
      sessionSpecific: false,
      maxAgeMinutes: -1,
      apiRequestInput: {
        method: "GET",
        url: "",
      }


    }
    let chatbotKnowledge: ChatbotKnowledge = {
      chatbotId: chatbotId,
      name: '',
      knowledgeText: '',
      knowledgeType: 'STATIC',
      contentSearchType: 'SEMANTIC',
      liveKnowledgeProperties: liveKnowledgeProperties
    }
    return chatbotKnowledge;
  }


  runKnowledgeDialog(chatbotKnowledge: ChatbotKnowledge): void {
    const dialogRef = this.dialog.open(ChatbotKnowledgeComponent, {
      data: {
        chatbotKnowledge: chatbotKnowledge,
      },
      width: '80%',
      disableClose: true,
    });

    dialogRef.afterClosed().subscribe((knowledge: ChatbotKnowledge) => {
      if (knowledge) {
        if (!knowledge.id) {
          this.createChatbotKnowledge(knowledge)
        } else {
          this.updateChatbotKnowledge(knowledge);
        }

      }

    });
  }

  createChatbotKnowledge(chatbotKnowledge: ChatbotKnowledge): void {
    this.knowledgeService.createKnowledge(this.chatbotId, chatbotKnowledge).subscribe(
      {
        next: (v: any) => {
          console.log("Knowledge Created");
          this.loadChatbotKnowledge(this.chatbotId);
        },
        error: (e: any) => {
          alert('Error: ' + e.error);
        },
        complete: () => {/*do nothing*/
        }
      }
    );
  }

  updateChatbotKnowledge(chatbotKnowledge: ChatbotKnowledge): void {
    this.knowledgeService.updateKnowledge(this.chatbotId, chatbotKnowledge).subscribe(
      {
        next: (v: any) => {
          console.log("Knowledge Updated");
          this.loadChatbotKnowledge(this.chatbotId);
        },
        error: (e: any) => {
          alert('Error: ' + e.error);
        },
        complete: () => {/*do nothing*/
        }
      }
    );
  }


  deleteChatbotKnowledge(chatbotKnowledge: ChatbotKnowledge): void {
    // this.mediaService.createMedia(this.chatbotId, chatbotMedia).subscribe(
    //     {
    //         next: (v: any) => {
    //             console.log("Media Created", v);
    //             this.loadChatbotMedia(this.chatbotId);
    //         },
    //         error: (e: any) => {
    //             alert('Error: ' + e.error);
    //         },
    //         complete: () => {/*do nothing*/
    //         }
    //     }
    // );
  }


  loadChatbotKnowledge(chatbotId: string) {
    this.isLoading = true;
    this.knowledgeService.getChatbotKnowledge(chatbotId).subscribe(
      {
        next: (value: any) => {
          this.isLoading = false;
          this.chatbotKnowledgeList = value;


          // for (let key of Object.keys(this.chatbotMediaList[0])) {
          //     // @ts-ignore
          //     this.keysOfDataArray.push(key);
          // }

          // @ts-ignore
          this.tableObj.dataSource = new MatTableDataSource(this.chatbotKnowledgeList);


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

