import {Component, Inject} from '@angular/core';
import {DataSlot, DataType} from '../../models/data-slot.model';
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {SharedMaterialModule} from '../../shared-material.module';
import {FormsModule} from '@angular/forms';
import {KeyValuePipe} from '@angular/common';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatRadioModule} from '@angular/material/radio';

@Component({
  selector: 'app-create-data-slot',
  imports: [SharedMaterialModule, FormsModule, FormsModule, KeyValuePipe, MatButtonModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatRadioModule],
  templateUrl: './create-data-slot.html',
  styleUrl: './create-data-slot.scss'
})
export class CreateDataSlot {
  dataSlot: DataSlot;
  existingSlots: DataSlot[];
  slotIndex: number;
  dataTypesMap: Map<String, DataType> = new Map<String, DataType>([
    ["Text", 'TEXT'],
    ["Numeric", 'NUMERIC'],
    ["Boolean", 'BOOLEAN'],
  ]);


  constructor(
    public dialogRef: MatDialogRef<CreateDataSlot>,
    @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.dataSlot = data.dataSlot;
    this.slotIndex = data.slotIndex;
    this.existingSlots = data.existingSlots;
  }


  /***
   * This function checks if the data slot is valid, the criteria is:
   * 1. Must have a valid name (javascript variable pattern)
   * 2. Must not have any other data slot with the same name
   * 3. Must have a data type
   */
  isDataSlotValid(): boolean {
    if (this.dataSlot.dataType === undefined || this.dataSlot.dataType === null)
      return false;

    if (!this.isDataSlotNameValid())
      return false;

    if (!this.isDataSlotNameUnique())
      return false;
    return true;
  }

  isDataSlotNameValid(): boolean {
    if (this.dataSlot.name === undefined )
      return false;
    return /^[a-zA-Z_$][a-zA-Z_$0-9]*$/.test(this.dataSlot.name)
  }

  isDataSlotNameUnique(): boolean {
    let isSlotPresent: boolean = false;
    if (this.slotIndex !== -1)
      return true;

    this.existingSlots.forEach( slot => {
      if (slot.name === this.dataSlot.name) {
        isSlotPresent = true;
        return true;
      }
      return false;
    });

    if (isSlotPresent)
      return false;

    return true;
  }


  ngOnInit(): void {
  }

  onNoClick(): void {
    this.dialogRef.close();
  }



}
