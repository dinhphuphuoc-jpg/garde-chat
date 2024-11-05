import {Component, OnInit} from '@angular/core';
import {MatDialog} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {ChatbotService} from "../service/chatbot.service";
import {ChatNode} from "../models/chat-node.model";
import {NodeTransition} from "../models/node-transition.model";
import {Properties} from "../models/properties.model";
import {DialogEditBotComponent} from "../dialog-edit-bot/dialog-edit-bot.component";
import {ActivatedRoute, Event, Router} from "@angular/router";
import {ChatbotSessionDataService} from "../service/chatbot-session-data.service";
import {HttpResponse} from "@angular/common/http";
import {Observer} from "rxjs";
import { saveAs } from 'file-saver';
import {
    DialogImportExportChatbotComponent
} from "../dialog-import-export-chatbot/dialog-import-export-chatbot.component";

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

    authorCanvasClick(event: MouseEvent, bot: Chatbot) {
        event.stopPropagation();
        this.router.navigateByUrl('/authorcanvas/' + bot.id);
    }

    chatbotSessionsClick(event: MouseEvent, bot: Chatbot) {
        event.stopPropagation();
        this.router.navigateByUrl('clientManageBots/' + bot.id +'/sessions');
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
                botTypingCharactersPerSecond: 0,
                readDelayCharactersPerSecond: 0,
            },
            twilioAccount: {
                accountSid: '',
                authToken: '',
                phoneNumber: ''
            },
            redcapAccount: {
                serverUrl: '',
                apiToken: '',
                sessionCardinalityType: 'UNIQUE_ACTIVE',
            }
        }
        this.openEditDialog(newBot);
    }

    editClick(event: MouseEvent, bot: Chatbot) {
        if (!bot)
            return
        this.openEditDialog(bot);
        event.stopPropagation();
    }

    dataReportsClick(event: MouseEvent, bot: Chatbot) {
        this.router.navigateByUrl('/clientreports/' + bot.id);
        event.stopPropagation();
    }

    dataDownloadClick(event: MouseEvent, bot: Chatbot) {
        if (bot.id)
        this.generateAndDownloadNewCSVData(bot.id);
        event.stopPropagation();
    }

    importExportBotClick(event: MouseEvent, bot: Chatbot) {
        this.openImportExportDialog(bot);
        // if (bot.id)
        //     this.saveBotExport(bot.id);
        event.stopPropagation();
    }



    generateAndDownloadNewCSVData(chatbotId: number) {
        // @ts-ignore
        this.chatbotSessionDataService.getChatbotSessionDataComboZip(chatbotId).subscribe((response: HttpResponse<Blob>) => {
            this.saveContentFromResponse(response);
        });
    }


    saveContentFromResponse(response:HttpResponse<Blob>) {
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
    }


    private openImportExportDialog(chatbot: Chatbot) {
        const dialogRef = this.dialog.open(DialogImportExportChatbotComponent, {
            data: chatbot,
            width: '80%',
            disableClose: true,
        });

        dialogRef.afterClosed().subscribe((result: Chatbot) => {
            this.loadBots();
        });
    }




    private openEditDialog(chatbot: Chatbot) {
        const dialogRef = this.dialog.open(DialogEditBotComponent, {
            data: chatbot,
            width: '80%',
            height: '80%',
            disableClose: true,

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
