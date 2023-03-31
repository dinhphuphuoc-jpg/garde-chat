import {Component, OnInit} from '@angular/core';
import {ChatbotService} from "../service/chatbot.service";
import {ChatbotSessionDataService} from "../service/chatbot-session-data.service";
import {ActivatedRoute} from "@angular/router";
import {FormControl} from "@angular/forms";


@Component({
    selector: 'chatbot-session-data-reports',
    templateUrl: './chatbot-session-data-reports.component.html',
    styleUrls: ['./chatbot-session-data-reports.component.scss']
})

export class ChatbotSessionDataReportsComponent implements OnInit {
    columnsFormControl = new FormControl('');

    constructor(private chatbotSessionDataService: ChatbotSessionDataService,
                private route: ActivatedRoute) {
    }

    public sessionData: any[] = [];
    public keysOfSessionData: any[] = [];
    public displayedColumns: any = [];
    public canRenderTable: boolean = false;



    ngOnInit(): void {

        this.route.paramMap.subscribe((params: any) => {
            let id = params.get('chatbotId');
            this.getChatbotSessionData(id);
        });
    }

    upateSelectedColumns(event:any) {
        this.displayedColumns = event.value;
        console.log(event);
    }

    private populateKeysOfSessionData() {
        let objKeys: any[] = [];
        if (!this.sessionData || this.sessionData.length === 0 || !this.sessionData[0])
            return;
        let firstObject: any = this.sessionData[0];

        for (let objKey in firstObject) {
            objKeys.push(objKey);
        }
        this.keysOfSessionData = objKeys;
    }

    tableHasData(): boolean{
        if (this.canRenderTable && this.sessionData.length >0 && this.displayedColumns.length > 0 )
            return true;
        return false;
    }

    getChatbotSessionData(chatbotId: number) {
        this.chatbotSessionDataService.getChatbotSessionData(chatbotId).subscribe({
            next: value => {
                this.sessionData = value;
                this.populateKeysOfSessionData();
                this.canRenderTable = true;
            },
            error: err => {
                console.log("Got in error", err);
            },
            complete: () => {
                console.log("Got in completed");
            }
        });
    }


}
