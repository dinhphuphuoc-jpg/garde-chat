import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {NodeTransition} from "../models/node-transition.model";
import {DataSlot} from "../models/data-slot.model";
import {Language} from "../models/language.model";
import {ChatbotService} from "../service/chatbot.service";
import {AuthoringUtilsService} from "../service/authoring-utils.service";
import {LlmModelDescriptor} from "../models/llm-model-descriptor.model";

const freeTextEntryKey: string = "FREE_TEXT_ENTRY";

@Component({
  selector: 'app-dialog-edit-node-transition',
  templateUrl: './dialog-edit-node-transition.component.html',
  styleUrls: ['./dialog-edit-node-transition.component.scss']
})
export class DialogEditNodeTransitionComponent implements OnInit {
  nodeTransition: NodeTransition;
  dataSlots: DataSlot[];
  llmModels: String[] = [];
  useDataSlots: boolean = false;
  selectedDataSlot: DataSlot | undefined;
  supportedModelsMap: Map<string, string> = new Map();
  shouldShowOptions: boolean = false;
  supportedLanguages: Language[] = [];

  constructor(
      public dialogRef: MatDialogRef<DialogEditNodeTransitionComponent>,
      private chatbotService: ChatbotService,
      private authoringUtilsService: AuthoringUtilsService,
      @Inject(MAT_DIALOG_DATA) public data: any,
  ) {

    this.nodeTransition = data.nodeTransition;
    this.llmModels = data.llmModels;
    this.supportedModelsMap = data.supportedModelsMap;
    this.dataSlots = data.dataSlots;
    if (this.nodeTransition.dataSlot) {
      this.useDataSlots = true;
      this.setSelectedDataSlot(this.nodeTransition.dataSlot);
    }
  }

  addAlternateLabelLanguage(languageCode: string) {
    if (!this.nodeTransition.alternateLanguageLabelArray) {
      this.nodeTransition.alternateLanguageLabelArray = [];
    }
    //check if the language is already there, if so, do nothing
    if (this.nodeTransition.alternateLanguageLabelArray.find(l => l.code === languageCode))
      return;

    this.nodeTransition.alternateLanguageLabelArray.push( {code: languageCode, value: ''} );
  }

  addProfile() {
    if (!this.nodeTransition.profile) {
      this.nodeTransition.profile = "";
    }
  }

  passThroughCheckBoxClick(event: Event) {
    event.preventDefault();
    this.nodeTransition.passThroughTransition = !this.nodeTransition.passThroughTransition;
    if (this.nodeTransition.passThroughTransition) {
      this.nodeTransition.text = "PASS THROUGH";
    } else {
      this.nodeTransition.text = "Text here";
    }
  }


  removeAlternateLabelLanguage(index: number) {
    this.nodeTransition.alternateLanguageLabelArray?.splice(index, 1);
  }

  removeProfile() {
    this.nodeTransition.profile = undefined;
  }


  getFlagIconBasedOnLanguage(languageCode: string): string {
    return this.authoringUtilsService.getFlagIconBasedOnLanguage(languageCode);
  }


  clearSlot() {
    this.nodeTransition.dataSlot = undefined;
    this.selectedDataSlot = undefined;
    this.shouldShowOptions = false;

  }

  changeUseDataSlotButton(event: any) {
    if (!event.value) {
      this.clearSlot();
    }
  }

  updateSelectedModel(event: any) {
    this.nodeTransition.llmModelDataSlot = event.value;
  }


  isDataSlotSelected(dataSlotName: string|undefined): boolean {
    if (!dataSlotName) return false;
    return !!this.getArrayOfSlotsNodeTransitionIsUsing().find( ds => ds === dataSlotName )
  }

  getArrayOfSlotsNodeTransitionIsUsing(): string[] {
    if (!this.nodeTransition.dataSlot) return [];
    return this.nodeTransition.dataSlot.split(",").map(s => s.trim());
  }


  toggleDataSlotColumn(dataSlotName: string |undefined) {
    let nodeTransitionDataSlot:string[] =[];
    if (!dataSlotName) return;
    if (!this.nodeTransition.dataSlot) {
      this.nodeTransition.dataSlot = "";
    }
    if (this.isDataSlotSelected(dataSlotName)) {
      nodeTransitionDataSlot =  this.getArrayOfSlotsNodeTransitionIsUsing();
      // @ts-ignore
      let indexToBeRemoved = nodeTransitionDataSlot.indexOf(dataSlotName);
      nodeTransitionDataSlot.splice(indexToBeRemoved, 1);
      this.nodeTransition.dataSlot = nodeTransitionDataSlot.join(',');
    } else {
      nodeTransitionDataSlot = this.getArrayOfSlotsNodeTransitionIsUsing();
      nodeTransitionDataSlot.push(dataSlotName);
      this.nodeTransition.dataSlot = nodeTransitionDataSlot.join(',');
    }

  }



  setSelectedDataSlot (slotName: string) {
    this.shouldShowOptions = false;
    if (slotName === "None") {
      this.nodeTransition.dataSlot = undefined;
    } else {
      this.nodeTransition.dataSlot = slotName;
      this.selectedDataSlot = this.dataSlots.find( ds => ds.name == slotName );
      if (this.selectedDataSlot /*&& (this.selectedDataSlot.dataType == 'NUMERIC' || this.selectedDataSlot.dataType == 'TEXT') || (this.selectedDataSlot && this.selectedDataSlot.dataType == 'BOOLEAN')*/)
        this.shouldShowOptions = true;
    }
  }

  ngOnInit(): void {
    this.chatbotService.getSupportedLanguages().subscribe({
      next: (value: Language[]) => {
        this.supportedLanguages = value;
      },
      error: (err: any) => {},
      complete: () => {},
    });

  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  onOkClick(): void {
  }
}
