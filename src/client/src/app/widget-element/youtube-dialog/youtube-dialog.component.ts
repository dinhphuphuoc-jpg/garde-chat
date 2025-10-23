import { Component, Inject, OnInit } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import {VideoViewingEvent} from "../../models/video-viewing-event.model";
import {VideoViewingLogService} from "../../service/video-viewing-log.service";

declare var YT: any;

interface YoutubeDialogData {
    youtubeVideoId: string;
    enforceWatchUntilEnd: boolean;
    canFastForward: boolean;
    chatbotSessionId: string;
}

@Component({
    selector: 'app-youtube-dialog',
    templateUrl: './youtube-dialog.component.html',
    styleUrls: ['./youtube-dialog.component.scss']
})
export class YoutubeDialogComponent implements OnInit {
    player: any;
    hasVideoEnded = false;

    constructor(
        public dialogRef: MatDialogRef<YoutubeDialogComponent>,
        private videoViewingLogService: VideoViewingLogService,
        @Inject(MAT_DIALOG_DATA) public data: YoutubeDialogData
    ) {}

    ngOnInit() {
        this.loadYoutubeApi();
    }

    // Loads the YouTube IFrame Player API
    loadYoutubeApi(): void {
        const existingScript = document.querySelector('script[src="https://www.youtube.com/iframe_api"]');
        if (!existingScript) {
            const tag = document.createElement('script');
            tag.src = 'https://www.youtube.com/iframe_api';
            const firstScriptTag = document.getElementsByTagName('script')[0];
            firstScriptTag.parentNode!.insertBefore(tag, firstScriptTag);
            // @ts-ignore
            window['onYouTubeIframeAPIReady'] = () => this.startVideo();
        } else {
            this.startVideo();
        }
    }

    // Initializes the YouTube player
    startVideo(): void {
        this.player = new YT.Player('yt-player', {
            videoId: this.data.youtubeVideoId,
            playerVars: {
                controls: this.data.canFastForward ? 1 : 0,
                disablekb: this.data.canFastForward ? 0 : 1, // Disable keyboard controls if cannot fast forward
                modestbranding: 1,
                rel: 0,
                showinfo: 0,
            },
            events: {
                onStateChange: this.onPlayerStateChange.bind(this),
                onError: this.onPlayerError.bind(this),
                onReady: this.onPlayerReady.bind(this),
            },
        });
    }


    // Closes the dialog
    closeDialog(): void {
        if (this.data.enforceWatchUntilEnd && !this.hasVideoEnded) {
            alert('Please watch the video until the end.');
            return;
        }
        this.dialogRef.close();
    }

    hideCloseButton(): boolean {
        return !(this.data.enforceWatchUntilEnd && !this.hasVideoEnded);
    }

    cleanTime() {
        return Math.round(this.player.getCurrentTime())
    }

    /* 4. It will be called when the Video Player is ready */
    onPlayerReady(event: any) {
        event.target.playVideo();
    }

    onPlayerError(event: any) {
        switch (event.data) {
            case 2:
                // console.log('' + this.videoId)
                break;
            case 100:
                break;
            case 101:
                break;
            case 150:
                break;
        }
    }



    /* 5. API will call this function when Player State changes like PLAYING, PAUSED, ENDED
    *  Handles YouTube player state changes
    */
    onPlayerStateChange(event: any) {
        const currentTime = this.player.getCurrentTime();
        const eventTypes = YT.PlayerState;

        // BUFFERING
        //     :
        //     3
        // CUED
        //     :
        //     5
        // ENDED
        //     :
        //     0
        // PAUSED
        //     :
        //     2
        // PLAYING
        //     :
        //     1
        // UNSTARTED
        //     :
        //     -1


        // console.log(event)
        let videoViewingEvent: VideoViewingEvent = {
            videoId: this.data.youtubeVideoId,
            videoTimeInSecondsAtEvent: currentTime,
            eventType: "unstarted",
            chatbotSessionId: this.data.chatbotSessionId
        }

        let shouldEmmitEvent:boolean = false;
        switch (event .data) {
            // @ts-ignore
            case window['YT'].PlayerState.PLAYING:
                videoViewingEvent.eventType = "playing";
                if (this.cleanTime() == 0) {
                    // console.log('started ' + this.cleanTime());
                } else {
                    // console.log('playing ' + this.cleanTime())
                };
                shouldEmmitEvent = true;
                break;
            // @ts-ignore
            case window['YT'].PlayerState.PAUSED:
                videoViewingEvent.eventType = "paused";
                if (this.player.getDuration() - this.player.getCurrentTime() != 0) {
                    // console.log('paused' + ' @ ' + this.cleanTime());
                };
                shouldEmmitEvent = true;
                break;
            // @ts-ignore
            case window['YT'].PlayerState.ENDED:
                videoViewingEvent.eventType = "ended"
                this.hasVideoEnded = true;
                shouldEmmitEvent = true;
                break;
        }

        if (shouldEmmitEvent) {
            this.saveVideoViewingEventLog(videoViewingEvent);
        }

    }


    saveVideoViewingEventLog(videoViewingEvent: VideoViewingEvent) {
        this.videoViewingLogService.addEvent(videoViewingEvent).subscribe( {
            next: (v: any) => {
                //do nothing
            },
            error: (e: any) => {
                // alert(e.error.errorMessage);
            },
            complete: () => {/*do nothing*/
            }
        } );
        if (videoViewingEvent.eventType == "ended") this.closeDialog();

    }

}