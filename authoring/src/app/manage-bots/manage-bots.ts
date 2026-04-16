import {Component, OnInit, ViewChild} from '@angular/core';
import {SharedMaterialModule} from '../shared-material.module';
import {MatPaginator} from '@angular/material/paginator';
import {MatSort, Sort} from '@angular/material/sort';
import {MatTableDataSource} from '@angular/material/table';
// import { saveAs } from 'file-saver';
import {Router} from '@angular/router';
// import {LiveAnnouncer} from '@angular/cdk/a11y';
import {Chatbot} from '../models/chatbot.model';
import {ChatbotService} from '../service/chatbot-service';
import {ChatbotSessionDataService} from '../service/chatbot-session-data-service';
import {LiveAnnouncer} from '@angular/cdk/a11y';
import {MatDialog} from '@angular/material/dialog';
import {ImportExportChatbot} from '../dialog/import-export-chatbot/import-export-chatbot';
import {ViewCustodiansChatbot} from '../dialog/view-custodians-chatbot/view-custodians-chatbot';
import {EditBot} from '../dialog/edit-bot/edit-bot';
import {HttpResponse} from '@angular/common/http';
import {saveAs} from 'file-saver';
import {ChatbotDashboard} from "../dialog/chatbot-dashboard/chatbot-dashboard";

import {catchError} from 'rxjs/operators';
import {FormsModule} from '@angular/forms';

@Component({
  selector: 'app-manage-bots',
  imports: [SharedMaterialModule, FormsModule],
  templateUrl: './manage-bots.html',
  styleUrl: './manage-bots.scss'
})
export class ManageBots  implements OnInit {

  bots: Chatbot[] = [];
  loading: boolean = false;

  selectedRow: Chatbot | null = null;
  hoveredRow: Chatbot | null = null;


  tableObj={
    "displayedColumns":[],
    "dataSource":new MatTableDataSource()
  }

  filterField: string = "title";
  filterValue: string = "";

  public keysOfTableDataArray: Array<{ columnName: string, isDisplayed: boolean, columnTitle: string }> = [
    { columnName: "id", isDisplayed: true, columnTitle: "ID" },
    { columnName: "title", isDisplayed: true, columnTitle: "Title" },
    { columnName: "urlId", isDisplayed: true, columnTitle: "URL ID" },
    { columnName: "custodians", isDisplayed: true, columnTitle: "Custodians" },
    { columnName: "editLockBy", isDisplayed: true, columnTitle: "Edit Lock by" },
    { columnName: "actions", isDisplayed: true, columnTitle: "Actions" }
  ];


  @ViewChild(MatSort) sort!: MatSort;
  @ViewChild(MatPaginator) paginator!: MatPaginator;

  @ViewChild(MatSort, {static: false}) set content(sort: MatSort) {
    this.tableObj.dataSource.sort = sort;
  }


  constructor(private chatbotService: ChatbotService,
              private dialog: MatDialog,
              public chatbotSessionDataService: ChatbotSessionDataService,
              public router: Router,
              private _liveAnnouncer: LiveAnnouncer,
  ) {
  }

  ngOnInit(): void {
    if (!this.keysOfTableDataArray.some(item => item.columnName === this.filterField)) {
      this.filterField = this.keysOfTableDataArray[0]?.columnName ?? "";
    }
    this.loadBots();
    this.resetDisplayColumns();
  }



  /**
   * Handles row selection on click
   */
  selectRow(row: Chatbot) {
    this.selectedRow = row;
  }

  /**
   * Checks if a row is selected
   */
  isRowSelected(row: Chatbot): boolean {
    return this.selectedRow === row;
  }

  /**
   * Handles mouse enter to show actions
   */
  onRowHover(row: Chatbot) {
    this.hoveredRow = row;
  }

  /**
   * Handles mouse leave to hide actions
   */
  onRowLeave(row: Chatbot) {
    if (this.hoveredRow === row) {
      this.hoveredRow = null;
    }
  }

  /**
   * Checks if actions should be visible for a row
   */
  isRowHovered(row: Chatbot): boolean {
    return this.hoveredRow === row;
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
          console.log("success");
          this.bots = v;
          this.loading = false;

          // @ts-ignore
          this.tableObj.dataSource = new MatTableDataSource(this.bots);
          this.tableObj.dataSource.sort = this.sort;
          this.tableObj.dataSource.paginator = this.paginator;
          this.configureFilterPredicate();
          this.applyFilter();
        },
        error: (e: Error) => {
          console.log("error");
          this.loading = false;
        },
        complete: () => {/*do nothing*/
          console.log("complete");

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

  resetDisplayColumns() {
    this.tableObj.displayedColumns = [];

    for (let item of this.keysOfTableDataArray) {
      if (item.isDisplayed === true)
        // @ts-ignore
        this.tableObj.displayedColumns.push(item.columnName);
    }
  }

  get filterableColumns() {
    return this.keysOfTableDataArray.filter(item => item.columnName !== "actions");
  }

  applyFilter() {
    const filterText = (this.filterValue || "").trim().toLowerCase();
    this.tableObj.dataSource.filter = filterText;
    if (this.tableObj.dataSource.paginator) {
      this.tableObj.dataSource.paginator.firstPage();
    }
  }

  clearFilter() {
    this.filterValue = "";
    this.applyFilter();
  }

  private configureFilterPredicate() {
    this.tableObj.dataSource.filterPredicate = (data: any, filter: string) => {
      const field = this.filterField || "title";
      let rawValue: any = (data as any)?.[field];

      if (field === "custodians") {
        rawValue = this.custodiansListString(data);
      } else if (field === "editLockBy") {
        rawValue = this.editLockedBy(data);
      }

      return String(rawValue ?? "").toLowerCase().includes(filter);
    };
  }


  newClick() {
    let newBot: Chatbot = {
      title: "",
      content: "",
      urlId: "",
      chatNodes: [],
      nodeTransitions: [],
      custodianSet: [],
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
      },
      editable: true,
    }
    this.openEditDialog(newBot);
  }

  editClick(event: MouseEvent, bot: Chatbot) {
    if (!bot)
      return
    this.openEditDialog(bot);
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

  viewCustodiansClick(event: MouseEvent, bot: Chatbot) {
    this.openViewCustodiansDialog(bot);
    event.stopPropagation();
  }

  custodiansListString(bot: Chatbot): string {
    if (!bot || !bot.custodianSet) return '';
    return bot.custodianSet.join(", ");
  }

  editLockedBy(bot: Chatbot): string {
    if (!bot || !bot.editLock) return '';
    return bot.editLock.username;
  }

  generateAndDownloadNewCSVData(chatbotId: string) {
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
    const dialogRef = this.dialog.open(ImportExportChatbot, {
      data: chatbot,
      width: '80%',
      disableClose: true,
    });

    dialogRef.afterClosed().subscribe((result: Chatbot) => {
      this.loadBots();
    });
  }

  private openViewCustodiansDialog(chatbot: Chatbot) {
    const dialogRef = this.dialog.open(ViewCustodiansChatbot, {
      data: chatbot,
      width: '80%',
      disableClose: true,
    });

    dialogRef.afterClosed().subscribe((result: Chatbot) => {
      //this.loadBots();
    });
  }




  private openEditDialog(chatbot: Chatbot) {
    const clonedBot = JSON.parse(JSON.stringify(chatbot));
    const dialogRef = this.dialog.open(EditBot, {
      data: clonedBot,
      width: '80%',
      height: '80%',
      disableClose: true,

    });

    dialogRef.afterClosed().subscribe((result: any) => {
      if (result) {
        if (!result.id) {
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
          this.chatbotService.saveBotHeader(result).subscribe(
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
        }
      } else {
        //do nothing
      }
    });
  }

  chatbotDashboardClick(event: MouseEvent, bot: Chatbot) {
    event.stopPropagation();
    this.openChatbotDashboardDialog(bot);
  }

  private openChatbotDashboardDialog(chatbot: Chatbot) {
    const dialogRef = this.dialog.open(ChatbotDashboard, {
      data: chatbot,
      disableClose: true,
    });

    dialogRef.afterClosed().subscribe((result: any) => {
      // No action needed after closing the dashboard dialog
      });
    }
}
