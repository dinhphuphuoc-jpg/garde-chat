import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {Chatbot} from "../models/chatbot.model";

import {SnackbarService} from "../service/snackbar.service";


@Component({
  selector: 'dialog-view-custodians-chatbot',
  templateUrl: './dialog-view-custodians-chatbot.component.html',
  styleUrls: ['./dialog-view-custodians-chatbot.component.scss']
})
export class DialogViewCustodiansChatbotComponent implements OnInit {
  public bot: Chatbot;


  constructor(
      public dialogRef: MatDialogRef<DialogViewCustodiansChatbotComponent>,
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

}
