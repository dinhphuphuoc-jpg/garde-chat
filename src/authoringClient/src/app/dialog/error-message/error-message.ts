import {Component, Inject} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from "@angular/material/dialog";
import {NgForOf, NgIf} from "@angular/common";
import {SharedMaterialModule} from '../../shared-material.module';

@Component({
  selector: 'app-error-message',
    imports: [SharedMaterialModule],
  templateUrl: './error-message.html',
  styleUrl: './error-message.scss'
})
export class ErrorMessage {
  error: any;
  errorTitle: string = '';
  errorArray: string[] = [];

  constructor(
    public dialogRef: MatDialogRef<ErrorMessage>,
    @Inject(MAT_DIALOG_DATA) private data:string,
  ) {
    this.error = this.data;
  }

  ngOnInit(): void {
    this.processErrorMessage()
  }

  processErrorMessage() {
    let errorString = '';
    if (typeof this.error == 'string')
      errorString = this.error;
    else {
      errorString = this.error.headers.get('chatbot-error-message') ? this.error.headers.get('chatbot-error-message') : this.error.headers.get('Message');
    }
    let errors =errorString.split('|');
    this.errorArray = [];
    this.errorTitle = errors[0];

    for(let i:number = 1; i< errors.length; i++) {
      this.errorArray.push(errors[i])
    }
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

}
