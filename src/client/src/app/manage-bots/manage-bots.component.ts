import {Component, OnInit} from '@angular/core';
import {MatDialog} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {ChatbotService} from "../service/chatbot.service";
import {ChatNode} from "../models/chat-node.model";
import {NodeTransition} from "../models/node-transition.model";
import {Properties} from "../models/properties.model";
import {DialogEditBotComponent} from "../dialog-edit-bot/dialog-edit-bot.component";
import {ActivatedRoute, Router} from "@angular/router";

@Component({
    selector: 'app-manage-bots',
    templateUrl: './manage-bots.component.html',
    styleUrls: ['./manage-bots.component.scss']
})
export class ManageBotsComponent implements OnInit {

    public bots: Chatbot[] = [];
    displayedColumns: string[] = ['id', 'title', 'rasaServerUrl', 'actions'];
    loading: boolean = false;
    userAuthorized = false;

    constructor(private chatbotService: ChatbotService,
                private dialog: MatDialog,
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
            rasaServerUrl: "",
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
