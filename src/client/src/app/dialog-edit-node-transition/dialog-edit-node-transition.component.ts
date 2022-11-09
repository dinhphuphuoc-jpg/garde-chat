import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {NodeTransition} from "../models/node-transition.model";
import {DataSlot, DataType} from "../models/data-slot.model";
import {ENTER} from "@angular/cdk/keycodes";
import {MatChipInputEvent} from "@angular/material/chips";
import {DataSlotOption} from "../models/data-slot-option.model";
import {Utterance} from "../models/utterance.model";

const freeTextEntryKey: string = "FREE_TEXT_ENTRY";

@Component({
  selector: 'app-dialog-edit-node-transition',
  templateUrl: './dialog-edit-node-transition.component.html',
  styleUrls: ['./dialog-edit-node-transition.component.scss']
})
export class DialogEditNodeTransitionComponent implements OnInit {
  nodeTransition: NodeTransition;
  dataSlots: DataSlot[];
  useDataSlots: boolean = false;
  addOnBlur:boolean = true;
  readonly separatorKeysCodes = [ENTER] as const;
  selectedDataSlot: DataSlot | undefined;
  shouldShowOptions: boolean = false;
  allowFreeTextEntry: boolean = false;

  constructor(
      public dialogRef: MatDialogRef<DialogEditNodeTransitionComponent>,
      @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    let freeTextDataSlotEntryIndex: number = data.nodeTransition.dataSlotOptions.indexOf(freeTextEntryKey)
    if (freeTextDataSlotEntryIndex >= 0) {
      this.allowFreeTextEntry = true;
      data.nodeTransition.dataSlotOptions.splice(freeTextDataSlotEntryIndex, 1);
    }

    this.nodeTransition = data.nodeTransition;
    this.dataSlots = data.dataSlots;
    if (this.nodeTransition.dataSlot) {
      this.useDataSlots = true;
      this.setSelectedDataSlot(this.nodeTransition.dataSlot);
    }
  }

  clearSlot() {
    this.nodeTransition.dataSlot = undefined;
    this.nodeTransition.dataSlotOptions = []
    this.selectedDataSlot = undefined;
    this.shouldShowOptions = false;

  }

  changeUseDataSlotButton(event: any) {
    if (!event.value) {
      this.clearSlot();
    }
  }

  editDataOptionEntry(dataSlotOption: DataSlotOption) {
    let newText = prompt('Enter text:', dataSlotOption.value === dataSlotOption.label ? dataSlotOption.label : dataSlotOption.value + "|" + dataSlotOption.label);


    if (newText) {

      let valueLabelArray: string[] = newText.split("|");
      if (valueLabelArray.length > 1) {
        dataSlotOption.value = valueLabelArray[0].trim();
        dataSlotOption.label = valueLabelArray[1].trim();
      } else {
        dataSlotOption.value = newText;
        dataSlotOption.label = newText;

      }
    }
  }


  updateDataSlot(event: any) {
    this.setSelectedDataSlot(event.value);
    this.nodeTransition.dataSlotOptions = [];
  }

  setSelectedDataSlot (slotName: string) {
    this.shouldShowOptions = false;
    if (slotName === "None") {
      this.nodeTransition.dataSlot = undefined;
      this.nodeTransition.dataSlotOptions = [];
    } else {
      this.nodeTransition.dataSlot = slotName;
      this.selectedDataSlot = this.dataSlots.find( ds => ds.name == slotName );
      if (this.selectedDataSlot /*&& (this.selectedDataSlot.dataType == 'NUMERIC' || this.selectedDataSlot.dataType == 'TEXT') || (this.selectedDataSlot && this.selectedDataSlot.dataType == 'BOOLEAN')*/)
        this.shouldShowOptions = true;
    }
  }

  addOption(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();
    if (value.length === 0) {
      event.chipInput!.clear();
      return;
    }

    if (this.selectedDataSlot?.dataType === 'NUMERIC') {
      if (!this.isNumber(value)) {
        alert("Value entered is not a number.")
        event.chipInput!.clear();
        return;
      }
    }

    let valueLabelArray: string[] = value.split("|");
    if (valueLabelArray.length > 1) {
      this.nodeTransition.dataSlotOptions.push(new DataSlotOption(valueLabelArray[0].trim(), valueLabelArray[1].trim()));
    } else {
      this.nodeTransition.dataSlotOptions.push(new DataSlotOption(value, value));
    }
    event.chipInput!.clear();
  }

  isNumber(n: any): boolean {
    return !isNaN(parseFloat(n)) && !isNaN(n - 0);
  }

  removeOption(example: DataSlotOption): void {
      let index = this.nodeTransition.dataSlotOptions.indexOf(example);
      if (index !== undefined && index >= 0) {
        this.nodeTransition.dataSlotOptions.splice(index, 1);
      }
  }

  ngOnInit(): void {
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  onOkClick(): void {
    let dataSlotOption: DataSlotOption = new DataSlotOption(freeTextEntryKey, freeTextEntryKey);
    if(this.allowFreeTextEntry)
      this.nodeTransition.dataSlotOptions.push(dataSlotOption);
    else {
      this.removeOption(dataSlotOption);
    }
  }
}
