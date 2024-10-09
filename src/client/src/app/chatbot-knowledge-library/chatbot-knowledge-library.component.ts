import {Component, OnInit} from '@angular/core';
import {MatDialog} from "@angular/material/dialog";
import {MatTableDataSource} from "@angular/material/table";
import {AuthService} from "../service/auth.service";
import {ActivatedRoute, Router} from "@angular/router";

import {ChatbotKnowledgeService} from "../service/chatbot-knowledge.service";
import {DialogChatbotKnowledgeComponent} from "../dialog-chatbot-knowledge/dialog-chatbot-knowledge.component";
import {ChatbotKnowledge} from "../models/chatbot-knowledge.model";


@Component({
    selector: 'chatbot-knowledge-library',
    templateUrl: './chatbot-knowledge-library.component.html',
    styleUrls: ['./chatbot-knowledge-library.component.scss']
})
export class ChatbotKnowledgeLibraryComponent implements OnInit {
    chatbotId: number = -1;
    isLoading: boolean = false;
    chatbotKnowledgeList: ChatbotKnowledge[] = [];

    tableObj={
        "displayedColumns":['name', 'actions'],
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


    tableHasDataToShow(): boolean {
        if (this.chatbotKnowledgeList.length > 0 && this.tableObj.displayedColumns.length > 0 )
            return true;
        return false;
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

    // addYoutubeVideoMedia() {
    //     if (this.chatbotId) {
    //         let chatbotMedia: ChatbotMedia = this.buildMedia(this.chatbotId, "YOUTUBE_VIDEO");
    //         this.runMediaDialog(chatbotMedia);
    //     }
    // }
    //

    buildKnowledge(chatbotId: number): ChatbotKnowledge {
        let chatbotKnowledge: ChatbotKnowledge = {
            chatbotId: chatbotId,
            name: '',
            knowledgeText: ''
        }
        return chatbotKnowledge;
    }


    runKnowledgeDialog(chatbotKnowledge: ChatbotKnowledge): void {
        const dialogRef = this.dialog.open(DialogChatbotKnowledgeComponent, {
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


    loadChatbotKnowledge(chatbotId: number) {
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
