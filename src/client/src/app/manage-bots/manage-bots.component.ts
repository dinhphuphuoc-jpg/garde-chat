import {AfterViewInit, ChangeDetectorRef, Component, OnInit, ViewChild} from '@angular/core';
import {MatDialog} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {ChatbotService} from "../service/chatbot.service";
import {DialogEditBotComponent} from "../dialog-edit-bot/dialog-edit-bot.component";
import {Router} from "@angular/router";
import {ChatbotSessionDataService} from "../service/chatbot-session-data.service";
import {HttpResponse} from "@angular/common/http";
import { saveAs } from 'file-saver';
import {
    DialogImportExportChatbotComponent
} from "../dialog-import-export-chatbot/dialog-import-export-chatbot.component";
import {MatSort, Sort} from "@angular/material/sort";
import {LiveAnnouncer} from "@angular/cdk/a11y";
import {MatTableDataSource} from "@angular/material/table";
import {MatPaginator} from "@angular/material/paginator";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
    selector: 'app-manage-bots',
    templateUrl: './manage-bots.component.html',
    styleUrls: ['./manage-bots.component.scss']
})
export class ManageBotsComponent implements OnInit {

    bots: Chatbot[] = [];
    loading: boolean = false;

    tableObj={
        "displayedColumns":[],
        "dataSource":new MatTableDataSource()
    }

    public keysOfTableDataArray: Array<{ columnName: string, isDisplayed: boolean, columnTitle: string }> = [
        { columnName: "id", isDisplayed: true, columnTitle: "ID" },
        { columnName: "title", isDisplayed: true, columnTitle: "Title" },
        { columnName: "actions", isDisplayed: true, columnTitle: "Actions" }
    ];


    @ViewChild(MatSort) sort!: MatSort;
    @ViewChild(MatPaginator) paginator!: MatPaginator;

    @ViewChild(MatSort, {static: false}) set content(sort: MatSort) {
        this.tableObj.dataSource.sort = sort;
    }


    constructor(private chatbotService: ChatbotService,
                private dialog: MatDialog,
                private changeDetectorRef: ChangeDetectorRef,
                public chatbotSessionDataService: ChatbotSessionDataService,
                public router: Router,
                private snackBar: MatSnackBar,
                private _liveAnnouncer: LiveAnnouncer,
    ) {
    }

    ngOnInit(): void {

            this.loadBots();
            this.resetDisplayColumns();

    }

    getColumnTitle(columnName: string): string {
        let arrayItem = this.keysOfTableDataArray.find(r => r.columnName === columnName);
        if (arrayItem)
            return arrayItem.columnTitle;
        return "";
    }

    formatDataIfNeeded(columnData: any, columnName: string): string | undefined {
        let formattedData: string = '';
        switch (columnName) {
            case "create_ts":
            case "finish_by":
            case "finish_ts":
            case "last_iteraction_ts":
            case "start_by":
            case "start_ts":
            case "callback_create_ts":
                if (!!!columnData)
                    return undefined;
                const date = new Date(columnData);
                formattedData = date.toLocaleString();
                break;
            default:
                formattedData = columnData;
                break
        }
        return formattedData;
    }


    /** Announce the change in sort state for assistive technology. */
    announceSortChange(sortState: Sort) {
        // This example uses English messages. If your application supports
        // multiple language, you would internationalize these strings.
        // Furthermore, you can customize the message to add additional
        // details about the values being sorted.
        if (sortState.direction) {
            this._liveAnnouncer.announce(`Sorted ${sortState.direction}ending`);
        } else {
            this._liveAnnouncer.announce('Sorting cleared');
        }
    }

    loadBots() {
        this.loading = true;

        this.chatbotService.getBots().subscribe(
            {
                next: (v: any) => {
                    this.bots = v;
                    this.loading = false;
                    // @ts-ignore
                    this.tableObj.dataSource = new MatTableDataSource(this.bots);
                    this.tableObj.dataSource.sort = this.sort;
                    this.tableObj.dataSource.paginator = this.paginator;
                },
                error: (e: Error) => {
                    this.loading = false;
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

    toggleCheckOut(event: MouseEvent, bot: Chatbot) {
        event.stopPropagation();
        // console.log('VALUE IS', bot.editable);
        // console.log(
        //     'EVENT IS',
        //     event
        // );
        if (!bot || !bot.id) return;
        if (!!bot.editable) {
            //check in
            this.chatbotService.checkinEdit(bot.id).subscribe({
                next: (data: any) => {
                    bot.editable = !bot.editable;
                },
                error: (err: any) => {
                    if (err.headers.get('Chatbot-Error-Message'))
                        this.showError(err.headers.get('Chatbot-Error-Message'));
                    else
                        this.showError('Error checking in the bot. Please try again later.');
                    event.preventDefault();
                },
                complete: () => {

                }
            });
        } else {
            //check out
            this.chatbotService.checkoutEdit(bot.id).subscribe( {
                next: (data: any) => {
                    bot.editable = !bot.editable;
                },
                error: (err: any) => {
                    if (err.headers.get('Chatbot-Error-Message'))
                        this.showError(err.headers.get('Chatbot-Error-Message'));
                    else
                        this.showError('Error checking out the bot. Please try again later.');
                    event.preventDefault();
                },
                complete: () => {

                }
            });
        }



    }

    showError(err: string) {
        this.snackBar.open(err, 'Close', {duration: 3000});
        this.changeDetectorRef.detectChanges();
    }


    resetDisplayColumns() {
        this.tableObj.displayedColumns = [];

        for (let item of this.keysOfTableDataArray) {
            if (item.isDisplayed === true)
                // @ts-ignore
                this.tableObj.displayedColumns.push(item.columnName);
        }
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
