import {Component, OnInit, ViewChild} from '@angular/core';
import {MatTableDataSource} from "@angular/material/table";
import {MatSort, Sort} from "@angular/material/sort";
import {MatPaginator} from "@angular/material/paginator";
import {ChatbotSessionDataService} from "../service/chatbot-session-data.service";
import {ActivatedRoute} from "@angular/router";
import {LiveAnnouncer} from "@angular/cdk/a11y";
import {MatDialog} from "@angular/material/dialog";
import {DialogNewSessionComponent} from "../dialog-new-session/dialog-new-session.component";
import {Chatbot} from "../models/chatbot.model";
import {ChatbotService} from "../service/chatbot.service";
import {DialogViewDataSlotsComponent} from "../dialog-view-dataslots/dialog-view-data-slots.component";
import {DialogViewTranscriptComponent} from "../dialog-view-transcript/dialog-view-transcript.component";
import {MatSnackBar} from "@angular/material/snack-bar";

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

  public keysOfSessionDataArray: Array<{ columnName: string, isDisplayed: boolean, columnTitle: string }> = [
    { columnName: "chatbot_session_id", isDisplayed: true, columnTitle: "Session ID" },
    { columnName: "label", isDisplayed: false, columnTitle: "Label" },
    { columnName: "is_anonymous", isDisplayed: false, columnTitle: "Anonymous flag" },
    { columnName: "chatbot_display_name", isDisplayed: false, columnTitle: "Display Name" },
    { columnName: "create_ts", isDisplayed: true, columnTitle: "Create Timestamp" },
    { columnName: "finish_by", isDisplayed: false, columnTitle: "Finish By" },
    { columnName: "finish_ts", isDisplayed: true, columnTitle: "Finished on" },
    { columnName: "initial_intent", isDisplayed: true, columnTitle: "Initial node" },
    { columnName: "last_iteraction_ts", isDisplayed: false, columnTitle: "Last Iteration" },
    { columnName: "persist_sftp_when_closed", isDisplayed: false, columnTitle: "Save on SFTP" },
    { columnName: "profile", isDisplayed: true, columnTitle: "Profile" },
    { columnName: "start_by", isDisplayed: false, columnTitle: "Start By" },
    { columnName: "start_ts", isDisplayed: true, columnTitle: "Start Timestamp" },
    { columnName: "status", isDisplayed: true, columnTitle: "Status" },
    { columnName: "status_reason", isDisplayed: false, columnTitle: "Reason" },
    { columnName: "user_display_name", isDisplayed: false, columnTitle: "User display name" },
    { columnName: "chatbot_id", isDisplayed: false, columnTitle: "Chatbot ID" },
    { columnName: "callback", isDisplayed: false, columnTitle: "Callback URL" },
    { columnName: "data_slots_json", isDisplayed: false, columnTitle: "DataSlots" },
    { columnName: "transcript_json", isDisplayed: false, columnTitle: "Transcript" },
    { columnName: "callback_id", isDisplayed: false, columnTitle: "Callback ID" },
    { columnName: "callback_status", isDisplayed: false, columnTitle: "Callback Status" },
    { columnName: "callback_attempts", isDisplayed: false, columnTitle: "Max Callback Attempts" },
    { columnName: "callback_create_ts", isDisplayed: false, columnTitle: "Callback timestamp"},
    { columnName: "callback_last_attempt_error_msg", isDisplayed: false, columnTitle: "Callback error" },
    { columnName: "callback_last_attempt_ts", isDisplayed: false, columnTitle: "Callback attempt timestamp" },
    { columnName: "actions", isDisplayed: true, columnTitle: "Actions" }
  ];



  // @ts-ignore
  @ViewChild(MatSort) sort: MatSort;
  // @ts-ignore
  @ViewChild(MatPaginator) paginator: MatPaginator;


  constructor(private chatbotSessionDataService: ChatbotSessionDataService,
              private chatbotService: ChatbotService,
              private route: ActivatedRoute,
              private dialog: MatDialog,
              private matSnackBar: MatSnackBar,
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

  viewDataSlotsClick(data:any) {
    const dialogRef = this.dialog.open(DialogViewDataSlotsComponent, {
      width: '80%',
      data: {
        chatbotSession: data,
      },
    });

    dialogRef.afterClosed().subscribe((result: any) => {
    });
  }

  viewConversationTranscriptClick(data: any) {
    const dialogRef = this.dialog.open(DialogViewTranscriptComponent, {
      width: '80%',
      data: {
        sessionId: data.chatbot_session_id,
        chatbot: this.chatbot,
      },
    });

    dialogRef.afterClosed().subscribe((result: any) => {
    });
  }

  async addToClipboard(text: string) {
    try {
      await navigator.clipboard.writeText(text);
      this.matSnackBar.open("Chatbot session link copied to clipboard", "Close", {duration: 2000});
    } catch (err) {
      this.matSnackBar.open("FAILED to copy chatbot session link to clipboard", "Close", {duration: 2000});
    }
  }

  copySessionLinkToClipboardClick (data: any) {
    const linkToBot = location.protocol + '//' + location.host +'/ubot/chatapp/'+ data.chatbot_session_id;
    this.addToClipboard(linkToBot);
  }

  loadSessions(chatbotId: number) {
      this.chatbotService.getBotById(chatbotId).subscribe({
        next: (value: any) => {
          this.chatbot = value;
          if (this.chatbot && this.chatbot.id) {
            this.getChatbotSessionData(this.chatbot.id);
            this.resetDisplayColumns();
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
    let arrayItem = this.keysOfSessionDataArray.find(r => r.columnName === columnName);
    if (arrayItem)
      arrayItem.isDisplayed = !arrayItem.isDisplayed;
    this.resetDisplayColumns();
  }

  getColumnTitle(columnName: string): string {
    let arrayItem = this.keysOfSessionDataArray.find(r => r.columnName === columnName);
    if (arrayItem)
      return arrayItem.columnTitle;
    return "";
  }

  resetDisplayColumns() {
    this.tableObj.displayedColumns = [];

    for (let item of this.keysOfSessionDataArray) {
      if (item.isDisplayed === true)
          // @ts-ignore
        this.tableObj.displayedColumns.push(item.columnName);
    }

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
