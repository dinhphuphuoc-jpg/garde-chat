import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";

@Component({
  selector: 'app-dialog-edit-utterance',
  templateUrl: './dialog-edit-utterance.component.html',
  styleUrls: ['./dialog-edit-utterance.component.scss']
})
export class DialogEditUtteranceComponent implements OnInit {
  public text: string;
  public label: string;

  constructor(
      public dialogRef: MatDialogRef<DialogEditUtteranceComponent>,
      @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.text = ''+data.text;
    this.label = data.label;
  }

  ngOnInit() {
  }

  onNoClick(): void {
    this.dialogRef.close();
  }
}
