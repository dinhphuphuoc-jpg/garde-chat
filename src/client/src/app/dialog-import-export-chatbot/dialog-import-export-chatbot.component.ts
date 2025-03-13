import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";
import {HttpResponse} from "@angular/common/http";
import {ChatbotService} from "../service/chatbot.service";
import {saveAs} from "file-saver";
import {DialogErrorMessageComponent} from "../dialog-error-message/dialog-error-message.component";
import {SnackbarService} from "../service/snackbar.service";


@Component({
  selector: 'dialog-import-export-chatbot',
  templateUrl: './dialog-import-export-chatbot.component.html',
  styleUrls: ['./dialog-import-export-chatbot.component.scss']
})
export class DialogImportExportChatbotComponent implements OnInit {
  public bot: Chatbot;

  public resultMessage: string|undefined;
  public resultSucceeded: boolean|undefined;
  public showButtons: boolean = true;
  public processing: boolean= false;
  public selectedOperation: string | undefined;
  public fileSelected: boolean = false;

  constructor(
      public dialogRef: MatDialogRef<DialogImportExportChatbotComponent>,
      private chatbotService: ChatbotService,
      @Inject(MAT_DIALOG_DATA) private data: Chatbot,
      private dialog: MatDialog,
      private snackBarService: SnackbarService,
  ) {
    this.bot = this.data;
  }

  ngOnInit(): void {
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  exportBotClick() {
    this.showButtons = false;
    this.selectedOperation = "EXPORT";
    if (this.bot.id)
      this.saveBotExport(this.bot.id);
  }

  onFileSelected(event: any) {
    const file: File = event.target.files[0];
    this.fileSelected = true;
    if (file && this.bot.id) {
      const reader = new FileReader();
      const chatbotId: string = this.bot.id;
      this.processing = true;
      reader.readAsText(file, "UTF-8");
      reader.onload = () => {
          this.callImportService(chatbotId, reader.result);
      }
      reader.onerror = (error) => {
        this.resultMessage = "Chatbot Import Error on reading the file: " + error;
        this.resultSucceeded = false;
      }
    }
  }

  callImportService(chatbotId:string, importContent: any) {
    this.processing = true;
    this.chatbotService.importChatbot(chatbotId, importContent).subscribe( {
      next: (v: any) => {
        this.resultMessage = "Chatbot Import Successfully.";
        this.resultSucceeded = true;
        this.processing = false;
      },
      error: (e: any) => {
        let detailedMessage: string =  e.headers.get('chatbot-error-message') ? e.headers.get('chatbot-error-message') : '';
        this.resultMessage = "Chatbot Import Error: " + detailedMessage;
        this.dialog.open(DialogErrorMessageComponent, {
          data: e,
          disableClose: true,
        });
        this.resultSucceeded = false;
        this.processing = false;
      },
      complete: () => {/*do nothing*/
      }
    });

  }

  importButtonClick() {
    this.selectedOperation = "IMPORT";
    this.resultSucceeded = undefined;
    this.showButtons = false;
  }

  saveBotExport(chatbotId: string) {
    this.processing = true;
    // @ts-ignore
    this.chatbotService.exportChatbotJson(chatbotId).subscribe({
      next: (response: any) => {
        this.saveContentFromResponse(response);
        this.resultSucceeded = true;
        this.resultMessage = "Chatbot exported."
        this.processing = false;
      },
      error: (e: any) => {
        let errorMessage: string |undefined = e.headers.get('chatbot-error-message') ? e.headers.get('chatbot-error-message') : e.headers.get('Message');
        if (errorMessage)
          this.resultMessage = "Chatbot Export Error: " + errorMessage;
        else
          this.resultMessage = "Unknown Chatbot Export Error."

        this.resultSucceeded = false;
        this.processing = false;

      },
      complete: () => {/*do nothing*/
      }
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

  toggleCheckOut() {
    if (!this.bot || !this.bot.id) return;
    if (!!this.bot.editable) {
      //check in
      this.chatbotService.checkinEdit(this.bot.id).subscribe({
        next: (data: any) => {
          this.bot.editable = false;
        },
        error: (err: any) => {
          if (err.headers.get('Chatbot-Error-Message'))
            this.showError(err.headers.get('Chatbot-Error-Message'));
          else
            this.showError('Error checking in the bot. Please try again later.');

        },
        complete: () => {

        }
      });
    } else {
      //check out
      this.chatbotService.checkoutEdit(this.bot.id).subscribe( {
        next: (data: any) => {
          this.bot.editable = true;
        },
        error: (err: any) => {
          if (err.headers.get('Chatbot-Error-Message'))
            this.showError(err.headers.get('Chatbot-Error-Message'));
          else
            this.showError('Error checking out the bot. Please try again later.');

        },
        complete: () => {

        }
      });
    }

  }

  showError(err: string) {
    this.snackBarService.openSnackBar(err, "error");
  }

}
