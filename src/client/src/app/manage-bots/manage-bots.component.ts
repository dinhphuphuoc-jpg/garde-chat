import {Component, OnInit} from '@angular/core';
import {MatDialog} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {ChatbotService} from "../service/chatbot.service";
import {ChatNode} from "../models/chat-node.model";
import {NodeTransition} from "../models/node-transition.model";
import {Properties} from "../models/properties.model";
import {DialogEditBotComponent} from "../dialog-edit-bot/dialog-edit-bot.component";
import {ActivatedRoute, Router} from "@angular/router";
import {ChatbotSessionDataService} from "../service/chatbot-session-data.service";
import {HttpResponse} from "@angular/common/http";
import {Observer} from "rxjs";
import { saveAs } from 'file-saver';

@Component({
    selector: 'app-manage-bots',
    templateUrl: './manage-bots.component.html',
    styleUrls: ['./manage-bots.component.scss']
})
export class ManageBotsComponent implements OnInit {

    public bots: Chatbot[] = [];
    displayedColumns: string[] = ['id', 'title', 'actions'];
    loading: boolean = false;
    userAuthorized = false;

    constructor(private chatbotService: ChatbotService,
                private dialog: MatDialog,
                public chatbotSessionDataService: ChatbotSessionDataService,
                private route: ActivatedRoute,
                public router: Router,
    ) {
    }

    ngOnInit(): void {
        this.loadBots();
    }

    loadBots() {
        this.loading = true;

        this.chatbotService.getBots().subscribe(
            {
                next: (v: any) => {
                    this.bots = v;
                    this.loading = false;
                    this.userAuthorized = true;
                },
                error: (e: Error) => {
                    this.loading = false;
                    this.userAuthorized = false;
                },
                complete: () => {/*do nothing*/
                }
            }
        );
    }

    authorCanvasClick(bot: Chatbot) {
        this.router.navigateByUrl('/authorcanvas/' + bot.id);
    }

    newClick() {
        let newBot: Chatbot = {
            title: "",
            content: "",
            urlId: "",
            chatNodes: [],
            nodeTransitions: [],
            properties: {
                dataSlots: [],
                initialSession: {
                    initialIntent: '',
                    label: '',
                    chatbotDisplayAvatar: '',
                    chatbotDisplayName: '',
                    userDisplayAvatar: '',
                    userDisplayName: '',
                    callbackUrl: ''
                },
                allowAnonymousSession: false,
                maxHoursDurationAnonymousSession: 0,
                maxOpenAnonymousSessions: 0,
                createSessionSecret: '',
                botTypingCharactersPerSecond: 0
            }
        }
        this.openEditDialog(newBot);
    }

    editClick(bot: Chatbot) {
        if (!bot)
            return
        this.openEditDialog(bot);
    }

    dataReportsClick(bot: Chatbot) {
        this.router.navigateByUrl('/clientreports/' + bot.id);
    }

    dataDownloadClick(bot: Chatbot) {
        if (bot.id)
        this.generateAndDownloadNewCSVData(bot.id);
    }


    generateAndDownloadNewCSVData(chatbotId: number) {

        // @ts-ignore
        this.chatbotSessionDataService.getChatbotSessionDataComboZip(chatbotId).subscribe((response: HttpResponse<Blob>) => {
            // Extract content disposition header
            const contentDisposition = response.headers.get('content-disposition');

            // Extract the file name
            if (contentDisposition !== null) {
                // @ts-ignore
                let filename = contentDisposition
                    .split(';')[1]
                    .split('filename')[1]
                    .split('=')[1]
                    .trim()
                    .match(/"([^"]+)"/)[1];

                const fileContent = response.body;
                // @ts-ignore
                const blob = new Blob([fileContent], { type: 'application/octet-stream' });
                saveAs(blob, filename);

            }

                    //
                    // const blob = new Blob([response], {
                    //     type: 'application/zip',
                    //
                    // });
                    // const url = window.URL.createObjectURL(blob);
                    // window.open(url);


        });

        //
        // this.chatbotSessionDataService.getChatbotSessionDataComboZip(chatbotId).subscribe({
        //     next: value => {
        //         const blob = new Blob([value], {
        //             type: 'application/zip'
        //         });
        //         const url = window.URL.createObjectURL(blob);
        //         window.open(url);
        //     },
        //     error: err => {
        //         console.log("Got in error", err);
        //     },
        //     complete: () => {
        //         console.log("Got in completed");
        //     }
        // });
    }

    private openEditDialog(chatbot: Chatbot) {
        const dialogRef = this.dialog.open(DialogEditBotComponent, {
            data: chatbot,
        });

        dialogRef.afterClosed().subscribe((result: Chatbot) => {
            if (result) {
                this.chatbotService.addBot(result).subscribe(
                    {
                        next: (v: any) => {
                            //success
                            this.loadBots();
                        },
                        error: (e: any) => {
                            //error
                            alert("Error saving the chatbot. If your creating a new chatbot, you must have administrator privileges, if you're modifying an existing bot, you need to have custodianship of the chatbot.");
                        },
                        complete: () => {
                            //done
                        }
                    }
                );
            } else {
                // console.log('Clicked cancel');
            }
            this.loadBots()
        });
    }

}
