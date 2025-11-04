import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material/dialog';
import {SharedMaterialModule} from '../../shared-material.module';
import {FormsModule} from '@angular/forms';
import {KeyValuePipe} from '@angular/common';

@Component({
  selector: 'app-chatbot-validation-errors',
  imports: [SharedMaterialModule, FormsModule, KeyValuePipe],
  templateUrl: './chatbot-validation-errors.html',
  styleUrl: './chatbot-validation-errors.scss'
})
export class ChatbotValidationErrors  implements OnInit {
  validationEntries: Map<string, string[]>;

  constructor(
    public dialogRef: MatDialogRef<ChatbotValidationErrors>,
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

