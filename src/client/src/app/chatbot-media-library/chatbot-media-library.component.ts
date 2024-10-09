import {Component, OnInit} from '@angular/core';
import {MatDialog} from "@angular/material/dialog";
import {ChatbotMediaLibraryService} from "../service/chatbot-media-library.service";
import {ChatbotMedia, MediaType} from "../models/chatbot-media.model";
import {MatTableDataSource} from "@angular/material/table";
import {environment} from "../../environments/environment";
import {AuthService} from "../service/auth.service";
import {ActivatedRoute, Router} from "@angular/router";
import {DialogChatbotMediaItemComponent} from "../dialog-chatbot-media-item/dialog-chatbot-media-item.component";
import {DialogErrorMessageComponent} from "../dialog-error-message/dialog-error-message.component";

@Component({
    selector: 'chatbot-media-library',
    templateUrl: './chatbot-media-library.component.html',
    styleUrls: ['./chatbot-media-library.component.scss']
})
export class ChatbotMediaLibraryComponent implements OnInit {
    chatbotId: number = -1;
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


    tableHasDataToShow(): boolean {
        if (this.chatbotMediaList.length > 0 && this.tableObj.displayedColumns.length > 0 )
            return true;
        return false;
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

    buildMedia(chatbotId: number, mediaType:MediaType): ChatbotMedia {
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
        const dialogRef = this.dialog.open(DialogChatbotMediaItemComponent, {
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
        const dialogRef = this.dialog.open(DialogErrorMessageComponent, {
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


    loadChatbotMedia(chatbotId: number) {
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
