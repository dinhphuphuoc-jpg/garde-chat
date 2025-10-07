import { Component } from '@angular/core';
import {FormsModule} from '@angular/forms';
import {SharedMaterialModule} from '../shared-material.module';
import {ChatbotMedia, MediaType} from '../models/chatbot-media.model';
import {MatTableDataSource} from '@angular/material/table';
import {ChatbotMediaLibraryService} from '../service/chatbot-media-library-service';
import {AuthService} from '../service/auth-service';
import {MatDialog} from '@angular/material/dialog';
import {ActivatedRoute, Router} from '@angular/router';
import {ChatbotMediaItem} from '../dialog/chatbot-media-item/chatbot-media-item';
import {ErrorMessage} from '../dialog/error-message/error-message';

@Component({
  selector: 'app-chatbot-media-library',
  imports: [FormsModule, SharedMaterialModule],
  templateUrl: './chatbot-media-library.html',
  styleUrl: './chatbot-media-library.scss'
})
export class ChatbotMediaLibrary {
  chatbotId: string = '';
  isLoading: boolean = false;
  chatbotMediaList: ChatbotMedia[] = [];

  tableObj={
    "displayedColumns":['name', 'mediaType', 'actions'],
    "dataSource":new MatTableDataSource()
  }

  constructor(private mediaService: ChatbotMediaLibraryService,
              private authService: AuthService,
              private dialog: MatDialog,
              private route: ActivatedRoute, private router: Router) {
  }

  ngOnInit(): void {
    // this.environmentApiUrl = environment.apiUrl;
    this.signInCheck();
    this.route.paramMap.subscribe((params:any) => {
      let id = params.get('chatbotId');
      this.chatbotId = id;
      this.loadChatbotMedia(this.chatbotId);
    })
  }

  signInCheck() {
    let isSignedin: boolean = this.authService.isUserSignedin();

    if (!isSignedin) {
      this.router.navigateByUrl('clientsignin');
      return;
    }

  }


  addImageMedia() {
    if (this.chatbotId) {
      let chatbotMedia: ChatbotMedia = this.buildMedia(this.chatbotId, "IMAGE");
      this.runMediaDialog(chatbotMedia);
    }
  }

  editMedia(mediaId: string) {
    let chatbotMedia = this.chatbotMediaList.find(media => media.id === mediaId);
    if (!chatbotMedia)
      return;
    this.runMediaDialog(chatbotMedia);
  }

  deleteMedia(mediaName: string) {
    let chatbotMedia = this.chatbotMediaList.find(media => media.name === mediaName);
    if (!chatbotMedia)
      return;

    //TODO: Here we check if the media is being currently in use, if so, prevent the deletion

    if (confirm("Are sure you want to delete this media? This can't be undone.") === true) {
      this.mediaService.deleteMedia(this.chatbotId, chatbotMedia).subscribe(v=> {
        this.loadChatbotMedia(this.chatbotId);
      }) ;
    }
  }

  addVideoMedia() {
    this.showErrorMessage('Media not yet supported.');
  }

  navigateBack() {
    this.router.navigateByUrl("/authorcanvas/" + this.chatbotId);
  }

  addYoutubeVideoMedia() {
    if (this.chatbotId) {
      let chatbotMedia: ChatbotMedia = this.buildMedia(this.chatbotId, "YOUTUBE_VIDEO");
      this.runMediaDialog(chatbotMedia);
    }
  }

  buildMedia(chatbotId: string, mediaType:MediaType): ChatbotMedia {
    let chatbotMedia: ChatbotMedia = {
      chatbotId: chatbotId,
      name: '',
      mediaContent: {
        defaultContent: '',
        alternateLanguageMediaContentList: []
      },
      mediaType: mediaType
    }
    return chatbotMedia;
  }


  runMediaDialog(chatbotMedia: ChatbotMedia): void {
    const dialogRef = this.dialog.open(ChatbotMediaItem, {
      data: {
        chatbotMedia: chatbotMedia,
      },
      width: '80%',
    });

    dialogRef.afterClosed().subscribe((media: ChatbotMedia) => {
      if (media) {
        // if (media.mediaType !== "IMAGE"){
        //     media.mediaContent.defaultContent = JSON.stringify(media.mediaContent.defaultContent);
        // }

        if (!media.id) {
          this.createChatbotMedia(media)
        } else {
          this.updateChatbotMedia(media);
        }

      }

    });
  }

  createChatbotMedia(chatbotMedia: ChatbotMedia): void {
    this.mediaService.createMedia(this.chatbotId, chatbotMedia).subscribe(
      {
        next: (v: any) => {
          // console.log("Media Created");
          this.loadChatbotMedia(this.chatbotId);
        },
        error: (e: any) => {
          this.showErrorMessage('Error: ' + e.error);
          this.loadChatbotMedia(this.chatbotId);
        },
        complete: () => {/*do nothing*/

        }
      }
    );
  }

  updateChatbotMedia(chatbotMedia: ChatbotMedia): void {
    this.mediaService.updateMedia(this.chatbotId, chatbotMedia).subscribe(
      {
        next: (v: any) => {
          // console.log("Media Updated");
          this.loadChatbotMedia(this.chatbotId);
        },
        error: (e: any) => {
          this.showErrorMessage('Error: ' + e.error);
          this.loadChatbotMedia(this.chatbotId);
        },
        complete: () => {/*do nothing*/

        }
      }
    );
  }

  showErrorMessage(err: any) {
    // let errorMessage: string = err.headers.get('chatbot-error-message') ? err.headers.get('chatbot-error-message') :  'An error occurred when checking in/out for editing, possibly you do not have custodianship of this chatbot.';
    const dialogRef = this.dialog.open(ErrorMessage, {
      data: err,
      disableClose: true,
    });
  }



  deleteChatbotMedia(chatbotMedia: ChatbotMedia): void {
    // this.mediaService.createMedia(this.chatbotId, chatbotMedia).subscribe(
    //     {
    //         next: (v: any) => {
    //             console.log("Media Created", v);
    //             this.loadChatbotMedia(this.chatbotId);
    //         },
    //         error: (e: any) => {
    //             alert('Error: ' + e.error);
    //         },
    //         complete: () => {/*do nothing*/
    //         }
    //     }
    // );
  }


  loadChatbotMedia(chatbotId: string) {
    this.isLoading = true;
    this.mediaService.getChatbotMediaLibrary(chatbotId).subscribe(
      {
        next: (value: any) => {
          this.isLoading = false;
          this.chatbotMediaList = value;


          // for (let key of Object.keys(this.chatbotMediaList[0])) {
          //     // @ts-ignore
          //     this.keysOfDataArray.push(key);
          // }

          // @ts-ignore
          this.tableObj.dataSource = new MatTableDataSource(this.chatbotMediaList);


        },
        error: (e: Error) => {
          console.log('Error happened here. ', e);
        },
        complete: () => {/*do nothing*/
        }
      }
    );
  }

}
