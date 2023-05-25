import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {ChatbotMedia} from "../models/chatbot-media.model";
import {Language} from "../models/language.model";
import {ChatbotService} from "../service/chatbot.service";
import {AuthoringUtilsService} from "../service/authoring-utils.service";

@Component({
  selector: 'dialog-chatbot-media-item',
  templateUrl: './dialog-chatbot-media-item.component.html',
  styleUrls: ['./dialog-chatbot-media-item.component.scss']
})
export class DialogChatbotMediaItemComponent implements OnInit {
  chatbotMedia: ChatbotMedia;
  tempType: string = '';
  tempIndex: number = -1;
  public supportedLanguages: Language[] = [];
  isValidMediaName: boolean = true;
  okButtonEnabled: boolean = false;


  constructor(public dialogRef: MatDialogRef<DialogChatbotMediaItemComponent>,
              private chatbotService: ChatbotService,
              private authoringUtilsService: AuthoringUtilsService,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatbotMedia = data.chatbotMedia;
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

  getFlagIconBasedOnLanguage(languageCode: string): string {
    return this.authoringUtilsService.getFlagIconBasedOnLanguage(languageCode);
  }

  addAlternateImageLanguage(languageCode: string) {
    // if (!this.nodeTransition.alternateLanguageLabelArray) {
    //   this.nodeTransition.alternateLanguageLabelArray = [];
    // }
    //check if the language is already there, if so, do nothing
    if (this.chatbotMedia.mediaContent.alternateLanguageMediaContentList.find(l => l.language === languageCode))
      return;

    this.chatbotMedia.mediaContent.alternateLanguageMediaContentList.push( {language: languageCode, content: ''} );
  }


  removeAlternateImageLanguage(index: number) {
    this.chatbotMedia.mediaContent.alternateLanguageMediaContentList?.splice(index, 1);
  }

  isYoutubeVideo(): boolean {
    return this.chatbotMedia.mediaType === "YOUTUBE_VIDEO";
  }

  validateMediaName() {
    if (this.chatbotMedia.name === undefined || this.chatbotMedia.name.length === 0) {
      this.isValidMediaName = true;
      this.okButtonEnabled = false;
    } else {
      this.isValidMediaName = /^[a-zA-Z_$][a-zA-Z_$0-9]*$/.test(this.chatbotMedia.name);
      this.okButtonEnabled = this.isValidMediaName;
    }
  }


  handleFileSelect(index: number, evt: any){
    let files = evt.target.files;
    let file = files[0];
    this.tempType = file.type;
    this.tempIndex = index;

    if (files && file) {
      let reader = new FileReader();

      reader.onload =this._handleReaderLoaded.bind(this);
      reader.readAsBinaryString(file);
    }
  }

  _handleReaderLoaded(readerEvt: any) {
    let binaryString = readerEvt.target.result;
    this.setMediaContent(btoa(binaryString));
  }

  setMediaContent(content: string) {
    let mediaContent: string = 'data:'+this.tempType+';base64,' + content;
    if (this.tempIndex === -1)
      this.chatbotMedia.mediaContent.defaultContent = mediaContent
    else {
      this.chatbotMedia.mediaContent.alternateLanguageMediaContentList[this.tempIndex].content = mediaContent
    }
    this.tempType = '';
    this.tempIndex = -1;
  }

  getFileInputId(index: number): string {
    return "fileInputId_"+index;
  }

  onNoClick(): void {
    this.dialogRef.close();
  }
}
