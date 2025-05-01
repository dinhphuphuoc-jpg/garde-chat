import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {NodeTransition} from "../models/node-transition.model";
import {DataSlot} from "../models/data-slot.model";
import {Language} from "../models/language.model";
import {ChatbotService} from "../service/chatbot.service";
import {AuthoringUtilsService} from "../service/authoring-utils.service";
import {LlmModelDescriptor} from "../models/llm-model-descriptor.model";
import {NodeTransitionDataSlotOption} from "../models/node-transition-dataslot-option.model";
import {DataSlotOptionPayload} from "../models/dataslot-option-payload.model";
import {AlternateLanguageEntry} from "../models/alternate-language-entry.model";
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
  llmModels: String[] = [];
  useDataSlots: boolean = false;
  selectedDataSlot: DataSlot | undefined;
  supportedModelsMap: Map<string, string> = new Map();
  shouldShowOptions: boolean = false;
  supportedLanguages: Language[] = [];
  dataSlotsArray: string[] = [];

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
    this.computeDataSlotsArrayAndComputeButtonDataOptionsIfNeeded();
  }

  buttonsOrLLMDetectToggle() {
    if (this.nodeTransition.dataSlotSettingType === 'LLM')
      this.nodeTransition.dataSlotSettingType = 'BUTTONS';
    else
      this.nodeTransition.dataSlotSettingType = 'LLM';
    console.log("Data slot setting type changed to " + this.nodeTransition.dataSlotSettingType);
  }

  addButtonOption() {
    let buttonOption: NodeTransitionDataSlotOption = new NodeTransitionDataSlotOption();
    if (!this.nodeTransition.transitionDataSlotOptions) {
      this.nodeTransition.transitionDataSlotOptions = [];
    }
    this.nodeTransition.transitionDataSlotOptions.push(buttonOption);
    console.log("Button added.  ");
  }

  removeButtonOption(buttonOption: NodeTransitionDataSlotOption) {
    let index = this.nodeTransition.transitionDataSlotOptions.indexOf(buttonOption);
    if (index > -1) {
      this.nodeTransition.transitionDataSlotOptions.splice(index, 1);
    }
  }

  computeDataSlotsArrayAndComputeButtonDataOptionsIfNeeded(): void {
    if (!this.nodeTransition.dataSlot) {
      this.dataSlotsArray = [];
    } else {
      this.dataSlotsArray = this.nodeTransition.dataSlot.split(",").map(s => s.trim());
    }
    if (this.nodeTransition.dataSlotSettingType === 'BUTTONS' && this.nodeTransition.transitionDataSlotOptions) {
      this.nodeTransition.transitionDataSlotOptions.forEach(nodeTransitionDataSlotOption   => {
        this.dataSlotsArray.forEach(dataSlot => {
          this.addDataSlotOptionIfNeeded(nodeTransitionDataSlotOption, dataSlot);
        });
        this.removeDataSlotOptionsOfNotUsedDataSlots(nodeTransitionDataSlotOption);
      });

    }
  }

  /**
   * Removes data slot options from the given nodeTransitionDataSlotOption that are not present in the current dataSlotsArray.
   *
   * @param {NodeTransitionDataSlotOption} nodeTransitionDataSlotOption - The object containing data slot payload options to be filtered.
   * @return {void} This method does not return a value.
   */
  removeDataSlotOptionsOfNotUsedDataSlots(nodeTransitionDataSlotOption: NodeTransitionDataSlotOption) {
    let dataSlotOptionsToRemove: DataSlotOptionPayload[] = [];
    nodeTransitionDataSlotOption.dataSlotPayloadOptions.forEach(dataSlotOptionPayload => {
      if (!this.dataSlotsArray.includes(dataSlotOptionPayload.dataSlotName)) {
        dataSlotOptionsToRemove.push(dataSlotOptionPayload);
      }
    });

    dataSlotOptionsToRemove.forEach(dataSlotOptionPayload => {
      let index = nodeTransitionDataSlotOption.dataSlotPayloadOptions.indexOf(dataSlotOptionPayload);
      if (index > -1) {
        nodeTransitionDataSlotOption.dataSlotPayloadOptions.splice(index, 1);
      }
    });

  }

  getTransitionDataOption(buttonOption: NodeTransitionDataSlotOption, dataSlotName: string): DataSlotOptionPayload | undefined {
    return buttonOption.dataSlotPayloadOptions.find(payloadOption => payloadOption.dataSlotName === dataSlotName);
  }

  addDataSlotOptionIfNeeded(nodeTransitionDataSlotOption: NodeTransitionDataSlotOption, dataSlot: string) {
    if (nodeTransitionDataSlotOption.dataSlotPayloadOptions.find(payloadOption => payloadOption.dataSlotName === dataSlot))
      return;
    let payloadOption: DataSlotOptionPayload = new DataSlotOptionPayload(dataSlot, "");
    nodeTransitionDataSlotOption.dataSlotPayloadOptions.push(payloadOption)
  }


  editAlternateLanguageDataSlotOption(nodeTransitionDataSlotOption: NodeTransitionDataSlotOption, languageKey: string) {
    let supportedLanguage = this.supportedLanguages.find( l => l.code === languageKey);
    if (!supportedLanguage)
      return;

    if (!nodeTransitionDataSlotOption.alternateLanguageArray) {
      nodeTransitionDataSlotOption.alternateLanguageArray = [];
    }

    let alternateLanguageEntryPosition = nodeTransitionDataSlotOption.alternateLanguageArray.findIndex( (l) => l.code === languageKey);
    let entryExistInCurrentArray: boolean = alternateLanguageEntryPosition !== -1 ? true : false;

    let alternateLanguageEntry: AlternateLanguageEntry;
    if (!entryExistInCurrentArray) {
      alternateLanguageEntry = new AlternateLanguageEntry();
      alternateLanguageEntry.code = languageKey;
      alternateLanguageEntry.value = '';
    } else {
      alternateLanguageEntry = nodeTransitionDataSlotOption.alternateLanguageArray[alternateLanguageEntryPosition]
    }

    let newText = prompt('Enter text for ' + supportedLanguage.name  + ' language: (Cancel will remove text if any)', alternateLanguageEntry.value);
    if (newText && newText.trim().length > 0) {
      alternateLanguageEntry.value = newText;
      if (!entryExistInCurrentArray) {
        nodeTransitionDataSlotOption.alternateLanguageArray.push(alternateLanguageEntry);
      }
    } else {
      if (entryExistInCurrentArray)
        nodeTransitionDataSlotOption.alternateLanguageArray.splice(alternateLanguageEntryPosition, 1);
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
    this.computeDataSlotsArrayAndComputeButtonDataOptionsIfNeeded();

  }

  updateTransitionDataOption(buttonOption: NodeTransitionDataSlotOption, dataSlotName: string, event: any){
    let dataSlotOptionPayload = buttonOption.dataSlotPayloadOptions.find(payloadOption => payloadOption.dataSlotName === dataSlotName);
    if (!dataSlotOptionPayload)
      return;
    dataSlotOptionPayload.dataSlotValue = event.currentTarget.value;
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
