import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {ChatbotMediaLibraryService} from "../service/chatbot-media-library.service";
import {ChatbotMedia, MediaType} from "../models/chatbot-media.model";
import {MatTableDataSource} from "@angular/material/table";
import {environment} from "../../environments/environment";
import {AuthService} from "../service/auth.service";
import {ActivatedRoute, Router} from "@angular/router";
import {DialogCreateDataSlotComponent} from "../dialog-create-data-slot/dialog-create-data-slot.component";
import {DialogChatbotMediaItemComponent} from "../dialog-chatbot-media-item/dialog-chatbot-media-item.component";
import {Chatbot} from "../models/chatbot.model";

@Component({
    selector: 'chatbot-media-library',
    templateUrl: './chatbot-media-library.component.html',
    styleUrls: ['./chatbot-media-library.component.scss']
})
export class ChatbotMediaLibraryComponent implements OnInit {
    chatbotId: number = -1;
    isLoading: boolean = false;
    chatbotMediaList: ChatbotMedia[] = [];
    public keysOfDataArray: any[] = [];

    tableObj={
        "displayedColumns":['label', 'mediaType', 'mediaContent', 'actions'],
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

    addVideoMedia() {
        alert('media not yet supported');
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
            label: '',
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
                    console.log("Media Created");
                    this.loadChatbotMedia(this.chatbotId);
                },
                error: (e: any) => {
                    alert('Error: ' + e.error);
                },
                complete: () => {/*do nothing*/
                }
            }
        );
    }

    updateChatbotMedia(chatbotMedia: ChatbotMedia): void {
        this.mediaService.updateMedia(this.chatbotId, chatbotMedia).subscribe(
            {
                next: (v: string) => {
                    console.log("Media Updated");
                    this.loadChatbotMedia(this.chatbotId);
                },
                error: (e: any) => {
                    alert('Error: ' + e.error);
                },
                complete: () => {/*do nothing*/
                }
            }
        );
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
