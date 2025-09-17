import {Component, OnInit} from '@angular/core';
import {MatDialog} from "@angular/material/dialog";
import {MatTableDataSource} from "@angular/material/table";
import {AuthService} from "../service/auth.service";
import {ActivatedRoute, Router} from "@angular/router";

import {ChatbotAiAssistantService} from "../service/chatbot-ai-assistant.service";
import {ChatbotAiAssistant} from "../models/chatbot-ai-assistant.model";
import {DialogChatbotAiAssistantComponent} from "../dialog-chatbot-ai-assistant/dialog-chatbot-ai-assistant.component";
import {
    DialogChatbotAiAssistantChatHxComponent
} from "../dialog-chatbot-ai-assistant-chat-hx/dialog-chatbot-ai-assistant-chat-hx.component";


@Component({
    selector: 'chatbot-ai-assistant',
    templateUrl: './chatbot-ai-assistant.component.html',
    styleUrls: ['./chatbot-ai-assistant.component.scss']
})
export class ChatbotAiAssistantComponent implements OnInit {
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

        const dialogRef = this.dialog.open(DialogChatbotAiAssistantComponent, {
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
        const dialogRef = this.dialog.open(DialogChatbotAiAssistantChatHxComponent, {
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
