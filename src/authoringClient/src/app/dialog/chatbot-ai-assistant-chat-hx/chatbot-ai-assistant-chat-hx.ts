import {AfterViewChecked, AfterViewInit, Component, ElementRef, Inject, OnInit, ViewChild} from '@angular/core';
import {SharedMaterialModule} from '../../shared-material.module';
import {FormsModule} from '@angular/forms';
import {ChatbotAiAssistant} from '../../models/chatbot-ai-assistant.model';
import {ChatbotSessionDescriptor} from '../../models/chatbot-session-descriptor.model';
import {MatTableDataSource, MatTableModule} from '@angular/material/table';
import {MatSort, MatSortModule, Sort} from '@angular/material/sort';
import {MatPaginator, MatPaginatorModule} from '@angular/material/paginator';
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {Router} from '@angular/router';
import {AuthService} from '../../service/auth-service';
import {ChatbotAiAssistantService} from '../../service/chatbot-ai-assistant-service';
import {LiveAnnouncer} from '@angular/cdk/a11y';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {MatProgressSpinnerModule} from '@angular/material/progress-spinner';


@Component({
  selector: 'app-chatbot-ai-assistant-chat-hx',
  imports: [SharedMaterialModule, FormsModule, MatButtonModule, MatDialogModule, MatIconModule, MatPaginatorModule, MatProgressSpinnerModule, MatSortModule, MatTableModule],
  templateUrl: './chatbot-ai-assistant-chat-hx.html',
  styleUrl: './chatbot-ai-assistant-chat-hx.scss',
  // animations: [
  //   trigger('detailExpand', [
  //     state('collapsed', style({height: '0px', minHeight: '0'})),
  //     state('expanded', style({height: '*'})),
  //     transition('expanded <=> collapsed', animate('225ms cubic-bezier(0.4, 0.0, 0.2, 1)')),
  //   ]),
  // ],

})
export class ChatbotAiAssistantChatHx  implements OnInit, AfterViewChecked, AfterViewInit {
  loading: boolean = false;
  public chatbotAiAssistant: ChatbotAiAssistant;
  public chatbotSessions: ChatbotSessionDescriptor[] = [];

  dataSource: MatTableDataSource<ChatbotSessionDescriptor>;
  columnsToDisplay = ['status', 'createTsMillis', 'finishTsMillis', 'sessionId'];
  columnsToDisplayWithExpand = [...this.columnsToDisplay, 'expand'];
  expandedSession: ChatbotSessionDescriptor | null = null;


  @ViewChild('history') private historyContainer!: ElementRef;

  @ViewChild(MatSort) sort!: MatSort;
  @ViewChild(MatPaginator) paginator!: MatPaginator;

  @ViewChild(MatSort, {static: false}) set content(sort: MatSort) {}


  constructor(public dialogRef: MatDialogRef<ChatbotAiAssistantChatHx>,
              @Inject(MAT_DIALOG_DATA) public data: any,
              private router: Router,
              private authService: AuthService,
              private assistantService: ChatbotAiAssistantService,
              private _liveAnnouncer: LiveAnnouncer,
  ) {
    this.chatbotAiAssistant = data.chatbotAiAssistant;
    this.dataSource = new MatTableDataSource();
  }



  formatDataIfNeeded(columnData: any, columnName: string): string | undefined {
    let formattedData: string = '';
    switch (columnName) {
      case "createTsMillis":
      case "finish_by":
      case "finishTsMillis":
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

  formatTimeDuration(milliseconds: number): string {
    // Calculate hours, minutes, and seconds
    const hours = Math.floor(milliseconds / (1000 * 60 * 60));
    const minutes = Math.floor((milliseconds % (1000 * 60 * 60)) / (1000 * 60));
    const seconds = Math.floor((milliseconds % (1000 * 60)) / 1000);


    // Construct the formatted string, omitting 0s
    const parts: string[] = [];
    if (hours > 0) parts.push(`${hours}h`);
    if (minutes > 0) parts.push(`${minutes}m`);
    if (seconds > 0) parts.push(`${seconds}s`);

    return parts.length > 0 ? parts.join(':') : '0s';
  }

  ngAfterViewChecked() {
  }

  ngOnInit(): void {
    this.signInCheck();
    this.loadAssistantHistory();
  }

  ngAfterViewInit() {
  }

  signInCheck() {
    let isSignedin: boolean = this.authService.isUserSignedin();

    if (!isSignedin) {
      this.router.navigateByUrl('clientsignin');
      return;
    }
  }


  loadAssistantHistory() {
    if (!this.chatbotAiAssistant)
      return;
    let chatbotId = this.chatbotAiAssistant.chatbotId;
    let assistantId = this.chatbotAiAssistant.id;
    if (!chatbotId || !assistantId)
      return;
    this.loading = true;
    this.assistantService.loadAiAssistantChatHx(chatbotId, assistantId).subscribe(
      {
        next: (value: any) => {
          this.dataSource = new MatTableDataSource(value.chatbotSessions);
          this.chatbotAiAssistant = value.aiAssistant;
          this.dataSource.paginator = this.paginator;
          this.dataSource.sort = this.sort;
          this.loading = false;
        },
        error: (e: Error) => {
          console.log('Error happened here. ', e);
          this.loading = false;
        },
        complete: () => {/*do nothing*/
          this.loading = false;
        }
      }
    );
  }

  getColumnTitle(columnName: string): string {
    switch (columnName) {
      case "status":
        return "Status";
        break;
      case "createTsMillis":
        return "Create datetime";
        break;
      case "finishTsMillis":
        return "Finish datetime";
        break;
      case "sessionId":
        return "Session ID";
        break;
      default:
        return "";
        break;
    }
  }

  getAssistantChatExchange(session: ChatbotSessionDescriptor): AssistantChatExchange[] {
    let exchange: AssistantChatExchange[] = [];

    if (!session.transcript || !session.transcript.entries)
      return exchange;

    for (let index = 0; index < session.transcript.entries.length; index++) {
      const entry = session.transcript.entries[index];
      if (entry.source !== 'CHATBOT')
        continue;

      if (!entry.content || !entry.content.llmMetadata || !entry.content.llmMetadata.assistantId)
        continue;

      let assistantId = entry.content.llmMetadata.assistantId;
      if (assistantId !== this.chatbotAiAssistant.id)
        continue;

      let previousEntry = session.transcript.entries[index - 1];

      let assistantChatExchange: AssistantChatExchange = {
        datetimeMillis: previousEntry && previousEntry.datetimeMillis ? previousEntry.datetimeMillis : 0,
        input: previousEntry && previousEntry.content && previousEntry.content.text ? previousEntry.content.text : '',
        modelName: entry.content.llmMetadata.modelName ? entry.content.llmMetadata.modelName : '',
        output: entry.content.text ? entry.content.text : '',
        inputTokenCount: entry.content.llmMetadata.inputTokenCount,
        outputTokenCount: entry.content.llmMetadata.outputTokenCount,
        responseTimeMs: entry.content.llmMetadata.responseTimeMs ? entry.content.llmMetadata.responseTimeMs : 0,
      }
      exchange.push(assistantChatExchange);
    }
    return exchange;
  }


  /** Announce the change in sort state for assistive technology. */
  announceSortChange(sortState: Sort) {
    if (sortState.direction) {
      this._liveAnnouncer.announce(`Sorted ${sortState.direction}ending`);
    } else {
      this._liveAnnouncer.announce('Sorting cleared');
    }
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  onOkClick(): void {
    this.dialogRef.close();
  }

}

export interface AssistantChatExchange {
  datetimeMillis: number;
  input: string;
  modelName: string;
  output: string;
  inputTokenCount: number;
  outputTokenCount: number;
  responseTimeMs: number;
}
