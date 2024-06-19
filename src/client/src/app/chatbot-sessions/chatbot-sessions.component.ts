import {Component, OnInit, ViewChild} from '@angular/core';
import {FormControl} from "@angular/forms";
import {MatTableDataSource} from "@angular/material/table";
import {MatSort, Sort} from "@angular/material/sort";
import {MatPaginator} from "@angular/material/paginator";
import {ChatbotSessionDataService} from "../service/chatbot-session-data.service";
import {ActivatedRoute} from "@angular/router";
import {LiveAnnouncer} from "@angular/cdk/a11y";
import {DialogEditChatnodeComponent} from "../dialog-edit-chatnode/dialog-edit-chatnode.component";
import {MatDialog} from "@angular/material/dialog";
import {DialogNewSessionComponent} from "../dialog-new-session/dialog-new-session.component";
import {Chatbot} from "../models/chatbot.model";
import {ChatbotService} from "../service/chatbot.service";
import {SessionRegisterModel} from "../models/session-register.model";

@Component({
  selector: 'app-chatbot-sessions',
  templateUrl: './chatbot-sessions.component.html',
  styleUrls: ['./chatbot-sessions.component.scss']
})
export class ChatbotSessionsComponent implements OnInit {
  chatbot: Chatbot | null = null;

  tableObj={
    "displayedColumns":[],
    "dataSource":new MatTableDataSource()
  }



  sessionData = [];
  public keysOfSessionData: any[] =
      ["chatbot_session_id",
    "label",
    "is_anonymous",
    "chatbot_display_name",
    "create_ts",
    "finish_by",
    "finish_ts",
    "initial_intent",
    "last_iteraction_ts",
    "persist_sftp_when_closed",
    "profile",
    "start_by",
    "start_ts",
    "status",
    "status_reason",
    "user_display_name",
    "chatbot_id",
    "callback",
    "data_slots_json",
    "transcript_json",
    "callback_id",
    "callback_status",
    "callback_attempts",
    "callback_create_ts",
    "callback_last_attempt_error_msg",
    "callback_last_attempt_ts"];

  // @ts-ignore
  @ViewChild(MatSort) sort: MatSort;
  // @ts-ignore
  @ViewChild(MatPaginator) paginator: MatPaginator;


  constructor(private chatbotSessionDataService: ChatbotSessionDataService,
              private chatbotService: ChatbotService,
              private route: ActivatedRoute,
              private dialog: MatDialog,
              private liveAnnouncer: LiveAnnouncer) {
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
      const chatbotId = params.get('chatbotId');
      this.loadSessions(chatbotId);
    });


  }

  loadSessions(chatbotId: number) {
      this.chatbotService.getBotById(chatbotId).subscribe({
        next: (value: any) => {
          this.chatbot = value;
          if (this.chatbot && this.chatbot.id) {
            this.getChatbotSessionData(this.chatbot.id);
            this.displayDefaultColumns();
          } else {
            alert("Error loading chatbot info.");
          }
        },
        error: (err: any) => {
          let errorMessage: string = 'Error loading the chatbot';
          if (err.headers.get('chatbot-error-message')) {
            errorMessage = err.headers.get('chatbot-error-message');
          }
          alert(errorMessage);
        },
        complete: () => {},
      });
  }

  displayDefaultColumns(): void {
    const defaultColumns: string[] = ["chatbot_session_id",
      "create_ts",
      "finish_ts",
      "initial_intent",
      "profile",
      "start_ts",
      "status"];

    for (let defaultColumn of defaultColumns) {
      // @ts-ignore
      this.tableObj.displayedColumns.push(defaultColumn);
    }
  }

  refreshList() {
    if (this.chatbot && this.chatbot.id)
      this.getChatbotSessionData(this.chatbot.id);
  }

  newSessionClick() {

    const dialogRef = this.dialog.open(DialogNewSessionComponent, {
      width: '80%',
      data: {
        chatbot: this.chatbot,
      },
    });

    dialogRef.afterClosed().subscribe((result: any) => {
      if (result) {
        result.createSessionSecret = this.chatbot?.properties.createSessionSecret;
        this.chatbotSessionDataService.registerChatbotSession(result).subscribe({
          next: (value: any) => {
            console.log(value);
            if (this.chatbot && this.chatbot.id)
              this.getChatbotSessionData(this.chatbot.id);
            // this.appBuildInfo = value.buildTime;
            // this.appEnvironment = value.environment;
          },
          error: (err: any) => {
            console.log(err);
          },
          complete: () => {
          },
        });

      }
    });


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

  toggleSelectedColumn(columnName: string) {
    if (this.isColumnSelected(columnName)) {
      // @ts-ignore
      let indexToBeRemoved = this.tableObj.displayedColumns.indexOf(columnName);
      this.tableObj.displayedColumns.splice(indexToBeRemoved, 1);
    } else {
      // @ts-ignore
      this.tableObj.displayedColumns.push(columnName);
    }
  }

  isColumnSelected(columnName: string): boolean {
    return !!this.tableObj.displayedColumns.find(c => c ===columnName);
  }

  tableHasDataToShow(): boolean {
    if (this.sessionData.length > 0 && this.tableObj.displayedColumns.length > 0 )
      return true;
    return false;
  }

  generateAndDownloadCSVData() {
    this.chatbotSessionDataService.downloadFile(this.sessionData, this.tableObj.displayedColumns, 'chatbotData');
  }

  getChatbotSessionData(chatbotId: number): any {
    this.chatbotSessionDataService.getChatbotSessionData(chatbotId).subscribe({
      next: value => {
        this.sessionData = value;

        // for (let key of Object.keys(this.sessionData[0])) {
        //   // @ts-ignore
        //   this.keysOfSessionData.push(key);
        // }

        // @ts-ignore
        this.tableObj.dataSource = new MatTableDataSource(this.sessionData);
        this.tableObj.dataSource.sort = this.sort;
        this.tableObj.dataSource.paginator = this.paginator;
      },
      error: err => {
        console.log("Got in error", err);
      },
      complete: () => {
        // console.log("Got in completed");
      }
    });
  }

}
