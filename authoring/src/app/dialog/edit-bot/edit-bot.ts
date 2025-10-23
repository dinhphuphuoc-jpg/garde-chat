import {Component, Inject} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {SharedMaterialModule} from '../../shared-material.module';
import {Chatbot} from '../../models/chatbot.model';
import {RedcapSessionCardinalityType} from '../../models/redcap-account.model';
import {MAT_DIALOG_DATA, MatDialogClose, MatDialogRef} from '@angular/material/dialog';
import {ChatbotService} from '../../service/chatbot-service';
import {SnackbarService} from '../../service/snackbar-service';

@Component({
  selector: 'app-edit-bot',
  imports: [FormsModule, SharedMaterialModule, MatDialogClose],
  templateUrl: './edit-bot.html',
  styleUrl: './edit-bot.scss'
})
export class EditBot {
  public bot: Chatbot;
  public botOpenAiApiKey: string | null = null;
  public cardinalityTypes: RedcapSessionCardinalityType[] = ['UNIQUE', 'UNIQUE_ACTIVE', 'MULTIPLE'];

  constructor(
    public dialogRef: MatDialogRef<EditBot>,
    private chatbotService: ChatbotService,
    private snackBarService: SnackbarService,
    @Inject(MAT_DIALOG_DATA) private data: Chatbot,
  ) {
    this.bot = data;
    if (this.bot.twilioAccount == null) {
      this.bot.twilioAccount = {authToken: '', accountSid: '', phoneNumber: ''};
    }
    if (this.bot.redcapAccount == null) {
      this.bot.redcapAccount = {serverUrl: '', apiToken: '', sessionCardinalityType: 'UNIQUE_ACTIVE'};
    }
  }

  ngOnInit(): void {
  }

  canClickOk(): boolean {
    if (this.bot.title.trim().length === 0 || this.bot.urlId.trim().length === 0) return false;
    return true;
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  setOpenAiApiKey() {
    if (this.botOpenAiApiKey && this.botOpenAiApiKey.length > 0) {
      this.bot.openAiApiKey = this.botOpenAiApiKey;
    }
  }

  getCardinalityTooltip(item: RedcapSessionCardinalityType): string {
    switch (item) {
      case 'UNIQUE':
        return 'UNIQUE: There will be only one session of the chatbot per REDCap recordId. The chatbot will not allow duplicated sessions.';
      case 'UNIQUE_ACTIVE':
        return 'UNIQUE_ACTIVE: There will be only one active session per REDCap recordId. The chatbot will only create a new session when the existing chatbot session is CLOSED.';
      case 'MULTIPLE':
        return 'MULTIPLE: The chatbot will create a new session, everytime the user launches the chatbot. By doing so, any previous sessions associated with that recordId will be closed by the system.';
      default:
        return '';
    }
  }

  isBotEditable(): boolean {
    if (!this.bot.id) return true;

    return !!this.bot.editable;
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
      this.chatbotService.checkoutEdit(this.bot.id).subscribe({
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
