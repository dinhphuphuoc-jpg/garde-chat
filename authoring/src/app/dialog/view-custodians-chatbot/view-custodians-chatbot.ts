import {Component, Inject} from '@angular/core';
import {SharedMaterialModule} from '../../shared-material.module';
import {FormsModule} from '@angular/forms';
import {Chatbot} from '../../models/chatbot.model';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material/dialog';

@Component({
  selector: 'app-view-custodians-chatbot',
  imports: [SharedMaterialModule, FormsModule],
  templateUrl: './view-custodians-chatbot.html',
  styleUrl: './view-custodians-chatbot.scss'
})
export class ViewCustodiansChatbot {
  public bot: Chatbot;


  constructor(
    public dialogRef: MatDialogRef<ViewCustodiansChatbot>,
    @Inject(MAT_DIALOG_DATA) private data: Chatbot,
  ) {
    this.bot = this.data;
  }

  ngOnInit(): void {
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

}
