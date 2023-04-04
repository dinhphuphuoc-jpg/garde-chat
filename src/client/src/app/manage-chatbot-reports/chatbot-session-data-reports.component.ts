import {Component, OnInit, ViewChild} from '@angular/core';
import {ChatbotSessionDataService} from "../service/chatbot-session-data.service";
import {ActivatedRoute} from "@angular/router";
import {FormControl} from "@angular/forms";
import {MatTableDataSource} from "@angular/material/table";
import {MatSort, Sort} from "@angular/material/sort";
import {LiveAnnouncer} from "@angular/cdk/a11y";


@Component({
    selector: 'chatbot-session-data-reports',
    templateUrl: './chatbot-session-data-reports.component.html',
    styleUrls: ['./chatbot-session-data-reports.component.scss']
})

export class ChatbotSessionDataReportsComponent implements OnInit {
    columnsFormControl = new FormControl('');

    tableObj={
        "displayedColumns":[],
        "dataSource":new MatTableDataSource()
    }


    sessionData = [];
    public keysOfSessionData: any[] = [];

    // @ts-ignore
    @ViewChild(MatSort) sort: MatSort;

    constructor(private chatbotSessionDataService: ChatbotSessionDataService,
                private route: ActivatedRoute,
                private liveAnnouncer: LiveAnnouncer) {
    }

    ngAfterViewInit() {
    }


    /** Announce the change in sort state for assistive technology. */
    announceSortChange(sortState: Sort) {
        // This example uses English messages. If your application supports
        // multiple language, you would internationalize these strings.
        // Furthermore, you can customize the message to add additional
        // details about the values being sorted.
        if (sortState.direction) {
            this.liveAnnouncer.announce(`Sorted ${sortState.direction}ending`);
        } else {
            this.liveAnnouncer.announce('Sorting cleared');
        }
    }


    ngOnInit(): void {
        this.route.paramMap.subscribe((params: any) => {
            let id = params.get('chatbotId');
            this.getChatbotSessionData(id);
        });
    }

    upateSelectedColumns(event:any) {
        this.tableObj.displayedColumns = event.value;
        console.log(event);
    }


    tableHasDataToShow(): boolean {
        if (this.sessionData.length > 0 && this.tableObj.displayedColumns.length > 0 )
            return true;
        return false;
    }

    getChatbotSessionData(chatbotId: number) {
        this.chatbotSessionDataService.getChatbotSessionData(chatbotId).subscribe({
            next: value => {
                this.sessionData = value;


                for (let key of Object.keys(this.sessionData[0])) {
                    // @ts-ignore
                    this.keysOfSessionData.push(key);
                }

                // @ts-ignore
                this.tableObj.dataSource = new MatTableDataSource(this.sessionData);
                this.tableObj.dataSource.sort = this.sort;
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
