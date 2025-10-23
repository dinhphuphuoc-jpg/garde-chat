import {Component, Inject} from '@angular/core';
import {ChatbotMedia} from '../../models/chatbot-media.model';
import {Language} from '../../models/language.model';
import {YoutubeVideo} from '../../models/youtube-video.model';
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {ChatbotService} from '../../service/chatbot-service';
import {AuthoringUtilsService} from '../../service/authoring-utils-service';
import {FormsModule} from '@angular/forms';
import {SharedMaterialModule} from '../../shared-material.module';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {MatMenuModule} from '@angular/material/menu';
import {MatTooltipModule} from '@angular/material/tooltip';


@Component({
  selector: 'app-chatbot-media-item',
  imports: [FormsModule, SharedMaterialModule, FormsModule, MatButtonModule, MatDialogModule, MatFormFieldModule, MatIconModule, MatInputModule, MatMenuModule, MatTooltipModule, ],
  templateUrl: './chatbot-media-item.html',
  styleUrl: './chatbot-media-item.scss'
})
export class ChatbotMediaItem {
  chatbotMedia: ChatbotMedia;
  tempType: string = '';
  tempIndex: number = -1;
  public supportedLanguages: Language[] = [];
  isValidMediaName: boolean = true;
  okButtonEnabled: boolean = false;
  youtubeVideo: YoutubeVideo |undefined;
  vimeoVideo: any;


  constructor(public dialogRef: MatDialogRef<ChatbotMediaItem>,
              private chatbotService: ChatbotService,
              private authoringUtilsService: AuthoringUtilsService,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatbotMedia = data.chatbotMedia;
    switch (this.chatbotMedia.mediaType) {
      case "YOUTUBE_VIDEO":
        if (!this.chatbotMedia.id) {
          this.youtubeVideo = new YoutubeVideo();
          this.chatbotMedia.mediaContent.defaultContent = this.youtubeVideo;
        } else {
          this.youtubeVideo = this.chatbotMedia.mediaContent.defaultContent;
        }
        break;
      case "VIMEO_VIDEO":
        break;
      default: //default is image
        break;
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

  isImage(): boolean {
    return this.chatbotMedia.mediaType === "IMAGE";
  }

  isYoutubeVideo(): boolean {
    return this.chatbotMedia.mediaType === "YOUTUBE_VIDEO";
  }

  isVimeoVideo(): boolean {
    return this.chatbotMedia.mediaType === "VIMEO_VIDEO";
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
      reader.onload = (e: any) => {
        this.setMediaContentImage(e.target.result);
      }
      reader.readAsDataURL(file);
    }
  }



  setMediaContentImage(content: string) {
    let mediaContent: any = content;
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
