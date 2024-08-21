import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";


@Component({
  selector: 'dialog-error-message',
  templateUrl: './dialog-error-message.component.html',
  styleUrls: ['./dialog-error-message.component.scss']
})
export class DialogErrorMessageComponent implements OnInit {
  error: any;

  constructor(
      public dialogRef: MatDialogRef<DialogErrorMessageComponent>,
      @Inject(MAT_DIALOG_DATA) private data:string,
  ) {
    this.error = this.data;
  }

  ngOnInit(): void {
  }

  renderErrorMessage(): string {
    if (typeof this.error == 'string')
      return this.error;
    else {
      return this.error.headers.get('chatbot-error-message') ? this.error.headers.get('chatbot-error-message') : this.error.headers.get('Message');
    }
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

}
