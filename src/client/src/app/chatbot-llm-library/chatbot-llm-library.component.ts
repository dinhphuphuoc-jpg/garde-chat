import {Component, OnInit} from '@angular/core';
import {MatDialog} from "@angular/material/dialog";
import {MatTableDataSource} from "@angular/material/table";
import {environment} from "../../environments/environment";
import {AuthService} from "../service/auth.service";
import {ActivatedRoute, Router} from "@angular/router";

import {ChatbotLlmService} from "../service/chatbot-llm.service";
import {DialogChatbotLlmComponent} from "../dialog-chatbot-llm/dialog-chatbot-llm.component";
import {ChatbotLlm} from "../models/chatbot-llm.model";
import {ChatbotMedia} from "../models/chatbot-media.model";

@Component({
    selector: 'chatbot-llm-library',
    templateUrl: './chatbot-llm-library.component.html',
    styleUrls: ['./chatbot-llm-library.component.scss']
})
export class ChatbotLlmLibraryComponent implements OnInit {
    chatbotId: number = -1;
    isLoading: boolean = false;
    chatbotLlmList: ChatbotLlm[] = [];

    tableObj={
        "displayedColumns":['name', 'llmType', 'actions'],
        "dataSource":new MatTableDataSource()
    }

    constructor(private llmService: ChatbotLlmService,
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
            this.loadChatbotLlm(this.chatbotId);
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
        if (this.chatbotLlmList.length > 0 && this.tableObj.displayedColumns.length > 0 )
            return true;
        return false;
    }


    addLlm() {
        if (this.chatbotId) {
            let chatbotLlm: ChatbotLlm = this.buildLlm(this.chatbotId);
            this.runLlmDialog(chatbotLlm);
        }
    }


    editLlm(llmId: string) {
        let chatbotLlm = this.chatbotLlmList.find(llm => llm.id === llmId);
        if (!chatbotLlm)
            return;
        this.runLlmDialog(chatbotLlm);
    }

    deleteLlm(llmName: string) {
        let chatbotLlm = this.chatbotLlmList.find(llm => llm.name === llmName);
        if (!chatbotLlm)
            return;

        //TODO: Here we check if the LLM is being currently in use, if so, prevent the deletion

        if (confirm("Are sure you want to delete? This can't be undone.") === true) {
            this.llmService.deleteLlm(this.chatbotId, chatbotLlm).subscribe(v=> {
                this.loadChatbotLlm(this.chatbotId);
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

    buildLlm(chatbotId: number): ChatbotLlm {
        let chatbotLlm: ChatbotLlm = {
            chatbotId: chatbotId,
            name: '',
        }
        return chatbotLlm;
    }


    runLlmDialog(chatbotLlm: ChatbotLlm): void {
        const dialogRef = this.dialog.open(DialogChatbotLlmComponent, {
            data: {
                chatbotLlm: chatbotLlm,
            },
            width: '80%',
        });

        dialogRef.afterClosed().subscribe((llm: ChatbotLlm) => {
            if (llm) {
                if (!llm.id) {
                    this.createChatbotLlm(llm)
                } else {
                    this.updateChatbotLlm(llm);
                }

            }

        });
    }

    createChatbotLlm(chatbotLlm: ChatbotLlm): void {
        this.llmService.createLlm(this.chatbotId, chatbotLlm).subscribe(
            {
                next: (v: any) => {
                    console.log("Llm Created");
                    this.loadChatbotLlm(this.chatbotId);
                },
                error: (e: any) => {
                    alert('Error: ' + e.error);
                },
                complete: () => {/*do nothing*/
                }
            }
        );
    }

    updateChatbotLlm(chatbotLlm: ChatbotLlm): void {
        this.llmService.updateLlm(this.chatbotId, chatbotLlm).subscribe(
            {
                next: (v: any) => {
                    console.log("LLM Updated");
                    this.loadChatbotLlm(this.chatbotId);
                },
                error: (e: any) => {
                    alert('Error: ' + e.error);
                },
                complete: () => {/*do nothing*/
                }
            }
        );
    }


    deleteChatbotLlm(chatbotLlm: ChatbotLlm): void {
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


    loadChatbotLlm(chatbotId: number) {
        this.isLoading = true;
        this.llmService.getChatbotLlm(chatbotId).subscribe(
            {
                next: (value: any) => {
                    this.isLoading = false;
                    this.chatbotLlmList = value;


                    // for (let key of Object.keys(this.chatbotMediaList[0])) {
                    //     // @ts-ignore
                    //     this.keysOfDataArray.push(key);
                    // }

                    // @ts-ignore
                    this.tableObj.dataSource = new MatTableDataSource(this.chatbotLlmList);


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
