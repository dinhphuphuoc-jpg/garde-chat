import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {ChatNode} from "../models/chat-node.model";
import {AlternateLanguageEntry} from "../models/alternate-language-entry.model";
import {COMMA, ENTER} from "@angular/cdk/keycodes";
import {MatChipInputEvent} from "@angular/material/chips";
import {Utterance} from "../models/utterance.model";
import {DataSlot} from "../models/data-slot.model";
import {ParamEntry} from "../models/param-entry.model";
import {ChatbotService} from "../service/chatbot.service";
import {Language} from "../models/language.model";
import {DialogEditNodeTransitionComponent} from "../dialog-edit-node-transition/dialog-edit-node-transition.component";
import {NodeTransition} from "../models/node-transition.model";
import {AuthoringUtilsService} from "../service/authoring-utils.service";
import {CdkDragDrop, moveItemInArray} from '@angular/cdk/drag-drop';
import {ChatbotMedia} from "../models/chatbot-media.model";
import {UUID} from "angular2-uuid";
import {ChatbotAiAssistant} from "../models/chatbot-ai-assistant.model";
import {DialogErrorMessageComponent} from "../dialog-error-message/dialog-error-message.component";
import {DialogEditUtteranceComponent} from "../dialog-edit-utterance/dialog-edit-utterance.component";

@Component({
  selector: 'app-dialog-edit-chatnode',
  templateUrl: './dialog-edit-chatnode.component.html',
  styleUrls: ['./dialog-edit-chatnode.component.scss']
})
export class DialogEditChatnodeComponent implements OnInit {
  addOnBlur:boolean = true;
  readonly separatorKeysCodes = [ENTER] as const;
  chatNode: ChatNode;
  dataSlots: DataSlot[];
  dataSlotsOptionsArray: string[];
  chatbotMediaList: ChatbotMedia [] = [];
  chatbotAiAssistantList: ChatbotAiAssistant [] = [];
  public supportedLanguages: Language[] = [];
  public currentNode: any;
  public outboundTransitions: any[] = [];

  constructor(
      public dialogRef: MatDialogRef<DialogEditChatnodeComponent>,
      private chatbotService: ChatbotService,
      private authoringUtilsService: AuthoringUtilsService,
      private dialog: MatDialog,
      @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatNode = data.chatNode;
    if (!this.chatNode.uuid) {
      this.chatNode.uuid = UUID.UUID();
    }
    this.setIdFromLabel();
    this.chatbotMediaList = data.chatbotMediaList;
    this.chatbotAiAssistantList = data.chatbotAiAssistantList;
    this.currentNode = data.currentNode;
    if (this.currentNode.edges) {
      this.outboundTransitions = this.currentNode.edges.filter((edge: any) => edge.source.mxObjectId === this.currentNode.mxObjectId);
    }

    this.outboundTransitions = this.outboundTransitions.sort((a, b) => {
      let ta = this.authoringUtilsService.getNodeTransitionFromJson(a.nodeTransition);
      let tb = this.authoringUtilsService.getNodeTransitionFromJson(b.nodeTransition);
      if (!ta || !tb) return -1;
      if (!ta.sequence) return 1;
      if (!tb.sequence) return -1;
      return ta.sequence - tb.sequence;
    });

    this.dataSlots = data.dataSlots;
    this.dataSlotsOptionsArray = [];
    this.dataSlots.forEach( dataSlot => this.dataSlotsOptionsArray.push(dataSlot.name) );
  }

  ngOnInit() {
    this.chatbotService.getSupportedLanguages().subscribe({
      next: (value: Language[]) => {
        this.supportedLanguages = value;
      },
      error: (err: any) => {},
      complete: () => {},
    });

  }

  getFlagIconBasedOnLanguage(languageCode: string): string {
    return this.authoringUtilsService.getFlagIconBasedOnLanguage(languageCode);
  }

  numericOnly(event: KeyboardEvent): boolean {
    const pattern = /[0-9\.\+\-\ ]/;
    //let inputChar = String.fromCharCode(event.key);

    if (!pattern.test(event.key)) {
      // non-numeric character was entered, prevent input
      event.preventDefault();
      return false;
    }
    return true;
  }

  updateDataSlot(event: any) {
    if (event.value === "None") {
      this.chatNode.dataSlotPreCondition = undefined;
    } else {
      this.chatNode.dataSlotPreCondition = event.value;
    }
  }

  addSlotDataEntry(dataSlotName: string){
    this.chatNode.addSlotDataEntry(dataSlotName, "");
  }

  removeSlotDataEntry(slotName: string | undefined) {
    let slotDataEntry: ParamEntry | undefined = this.chatNode.slotDataEntries.find(e => e.name === slotName );
    if (!slotDataEntry)
      return;
    let index: number = this.chatNode.slotDataEntries.indexOf(slotDataEntry);
    this.chatNode.slotDataEntries.splice(index, 1);
  }

  setIdFromLabel() {
    let prefix: string = this.chatNode.label.trim().length === 0 ? 'node' : this.chatNode.label.trim().toLowerCase().replace(/[^a-zA-Z 0-9]+/g,'').replace(/ /g, '-');
    this.chatNode.id = prefix + '-' + this.chatNode.uuid;
  }

  setNodeType(e: any) {
    console.log(e);
    if (e.currentTarget.id !== "cbxStartNode") this.chatNode.startNode = false;
    if (e.currentTarget.id !== "cbxFinishNode") this.chatNode.finishNode = false;
    if (e.currentTarget.id !== "cbxAiAssistantNode") this.chatNode.aiAssistantNode = false;
  }

  addExample(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();
    if (value) {
      this.chatNode.addMatchingExample(value);
    }
    event.chipInput!.clear();
  }

  addUtterance(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();

    if (value) {
      this.chatNode.addText(value);
    }
    event.chipInput!.clear();
  }

  editUtteranceTextClick(utterance: Utterance) {
    // let errorMessage: string = err.headers.get('chatbot-error-message') ? err.headers.get('chatbot-error-message') :  'An error occurred when checking in/out for editing, possibly you do not have custodianship of this chatbot.';
    if (utterance.utteranceText)
    this.editText(utterance.utteranceText, 'Edit utterance:').then(newText => {
      utterance.utteranceText = newText;
    });
  }

  userPauseToggleClick(utterance: Utterance) {
    utterance.userPause = !utterance.userPause;
    if (utterance.userPause && (utterance.mediaName)) {
      alert("Media will not be displayed when user pause is present");
    }
  }


  editText(textToEdit: string, label: string): Promise<string> {
    return new Promise<string>((resolve, reject) => {
      const dialogRefUtterance = this.dialog.open(DialogEditUtteranceComponent, {
        width: '80%',
        data: {
          label: label,
          text: textToEdit,
        },
        disableClose: true,
      });

      dialogRefUtterance.afterClosed().subscribe((result: any) => {
        if (result === '') {
          resolve(result)
        } else if (result) {
          resolve(result);
        } else {
          resolve(textToEdit);
        }
      });
    });
  }

  getMediaIcon(chatbotMediaName: string) : string {
    let foundMedia: ChatbotMedia | undefined = this.chatbotMediaList.find(media => media.name === chatbotMediaName);
    let returnValue = 'image';
    if (foundMedia) {
      switch (foundMedia.mediaType) {
        case "IMAGE":
          returnValue = 'image';
          break;
        case "VIMEO_VIDEO":
          returnValue = 'smart_display';
          break;
        case "YOUTUBE_VIDEO":
          returnValue = 'smart_display';
          break;
        default:
          break;
      }
    }

    return returnValue;
  }



  editUtteranceProfileClick(utterance: Utterance) {
    if (!utterance.profile) {
      utterance.profile = '';
    }

    this.editText(utterance.profile, 'Profile (multiple profiles, separate by "|"): ').then(newText => {
      utterance.profile = newText.trim();
    });

  }

  setMediaOnUtteranceClick(utterance: Utterance, mediaName: string| undefined) {
    utterance.mediaName = mediaName;
  }

  editAlternateLanguageUtterance(utterance: Utterance, languageKey: string) {
    let supportedLanguage = this.supportedLanguages.find( l => l.code === languageKey);
    if (!supportedLanguage)
      return;

    if (!utterance.alternateLanguageArray) {
      utterance.alternateLanguageArray = [];
    }

    let alternateLanguageEntryPosition = utterance.alternateLanguageArray.findIndex( (l) => l.code === languageKey);
    let entryExistInCurrentArray: boolean = alternateLanguageEntryPosition !== -1 ? true : false;

    let alternateLanguageEntry: AlternateLanguageEntry;
    if (!entryExistInCurrentArray) {
      alternateLanguageEntry = new AlternateLanguageEntry();
      alternateLanguageEntry.code = languageKey;
      alternateLanguageEntry.value = '';
    } else {
      alternateLanguageEntry = utterance.alternateLanguageArray[alternateLanguageEntryPosition]
    }

    let newText = prompt('Enter text for ' + supportedLanguage.name  + ' language: (Cancel will remove text if any)', alternateLanguageEntry.value);
    if (newText && newText.trim().length > 0) {
      alternateLanguageEntry.value = newText;
      if (!entryExistInCurrentArray) {
        utterance.alternateLanguageArray.push(alternateLanguageEntry);
      }
    } else {
      if (entryExistInCurrentArray)
        utterance.alternateLanguageArray.splice(alternateLanguageEntryPosition, 1);
    }
  }

  removeExample(example: string): void {
    const index = this.chatNode.matchingExamples.indexOf(example);
    if (index >= 0) {
      this.chatNode.matchingExamples.splice(index, 1);
    }
  }

  removeUtterance(utterance: Utterance): void {
    const index = this.chatNode.utterances.indexOf(utterance);
    if (index >= 0) {
      this.chatNode.utterances.splice(index, 1);
    }
  }


  onNoClick(): void {
    this.dialogRef.close();
  }


  openEditNodeTransitionDialog(selectedNode: any): void {
    let jsonNodeTransition: string = selectedNode.nodeTransition;
    let nodeTransition = this.authoringUtilsService.getNodeTransitionFromJson(jsonNodeTransition);
    const dialogRef = this.dialog.open(DialogEditNodeTransitionComponent, {
      width: '80%',
      data: {
        nodeTransition: nodeTransition,
        currentNode: selectedNode,
        dataSlots: this.dataSlots
      },
    });

    dialogRef.afterClosed().subscribe((result: any) => {
      if (result) {
        if (selectedNode) {
          selectedNode.nodeTransition = this.authoringUtilsService.getJsonStringFromNodeTransition(result);
          selectedNode.value = result.text;
        }

      }
    });
  }

  getLabelAndConditionExpressionNodeTransition(edge:any): string {
    let nodeTransition: NodeTransition | null = this.authoringUtilsService.getNodeTransitionFromJson(edge.nodeTransition);
    if (!nodeTransition) return "Undefined transition";
    let returnValue = nodeTransition.text;

    if (nodeTransition.conditionExpression && nodeTransition.conditionExpression.length > 0) {
      returnValue = returnValue + " (" + nodeTransition.conditionExpression + ")";

    }
    return returnValue;
  }

  drop(event: CdkDragDrop<any[]>) {
    moveItemInArray(this.outboundTransitions, event.previousIndex, event.currentIndex);

    for(let i=0; i< this.outboundTransitions.length; i++) {
      let outboundTransition = this.outboundTransitions[i];
      let nodeTransition: NodeTransition | null = this.authoringUtilsService.getNodeTransitionFromJson(outboundTransition.nodeTransition);
      if (!nodeTransition)
        continue;
      nodeTransition.sequence = i+1;
      outboundTransition.nodeTransition = this.authoringUtilsService.getJsonStringFromNodeTransition(nodeTransition);
    }

    // console.log(this.outboundTransitions);
  }

  utteranceDrop(event: CdkDragDrop<any[]>) {
    moveItemInArray(this.chatNode.utterances, event.previousIndex, event.currentIndex);

    // for(let i=0; i< this.chatNode.utterances.length; i++) {
    //   let utterance = this.chatNode.utterances[i];
    //   let nodeTransition: NodeTransition | null = this.authoringUtilsService.getNodeTransitionFromJson(utterance.nodeTransition);
    //   if (!nodeTransition)
    //     continue;
    //   nodeTransition.sequence = i+1;
    //   utterance.nodeTransition = this.authoringUtilsService.getJsonStringFromNodeTransition(nodeTransition);
    // }

    // console.log(this.outboundTransitions);
  }


  getEdgeLanguagesArray(edge: any): AlternateLanguageEntry[] {
    let nodeTransition: NodeTransition | null = this.authoringUtilsService.getNodeTransitionFromJson(edge.nodeTransition);
    if (!nodeTransition || !nodeTransition.alternateLanguageLabelArray)
      return [];
    return nodeTransition.alternateLanguageLabelArray;
  }
}
