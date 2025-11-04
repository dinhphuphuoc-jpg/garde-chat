import {Component, Inject, OnInit} from '@angular/core';
import {SharedMaterialModule} from '../../shared-material.module';
import {FormsModule} from '@angular/forms';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material/dialog';
import {KeyValuePipe} from '@angular/common';

@Component({
  selector: 'app-view-data-slots',
  imports: [SharedMaterialModule, FormsModule, KeyValuePipe],
  templateUrl: './view-data-slots.html',
  styleUrl: './view-data-slots.scss'
})
export class ViewDataSlots implements OnInit {
  chatbotSession: any;
  dataSlots: any;


  constructor(public dialogRef: MatDialogRef<ViewDataSlots>,
              @Inject(MAT_DIALOG_DATA) public data: any) {
    this.chatbotSession = data.chatbotSession;

    this.dataSlots = JSON.parse(this.chatbotSession.data_slots_json);
  }


  ngOnInit(): void {
  }


}
