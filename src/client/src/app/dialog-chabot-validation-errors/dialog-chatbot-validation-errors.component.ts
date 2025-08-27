import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";


@Component({
  selector: 'dialog-chatbot-validation-errors',
  templateUrl: './dialog-chatbot-validation-errors.component.html',
  styleUrls: ['./dialog-chatbot-validation-errors.component.scss']
})
export class DialogChatbotValidationErrorsComponent implements OnInit {
  validationEntries: Map<string, string[]>;

  constructor(
      public dialogRef: MatDialogRef<DialogChatbotValidationErrorsComponent>,
      @Inject(MAT_DIALOG_DATA) private data:any,
  ) {
    this.validationEntries = this.data;
  }

  ngOnInit(): void {
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

}
