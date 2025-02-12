import {
  AfterViewInit,
  Component, EventEmitter, Input,
  OnInit, Output,
} from '@angular/core'
import {DomSanitizer} from "@angular/platform-browser";
import {VideoViewingEvent} from "../../models/video-viewing-event.model";
import {UUID} from "angular2-uuid";

declare var YT: any

@Component({
  selector: 'chat-youtube-player',
  templateUrl: './chat-youtube-player.component.html',
  styleUrls: ['./chat-youtube-player.component.css'],
})
export class ChatYoutubePlayerComponent implements OnInit, AfterViewInit {

  /* 1. Some required variables which will be used by YT API*/
  // public YT: any;

  @Input()
  public videoId: string = '';
  @Input()
  public sessionId: string = '';
  public player: any;
  public reframed: Boolean = false;
  public playerId: string = '';
  @Output()
  videoEventEmitter: EventEmitter<VideoViewingEvent> = new EventEmitter();

  isRestricted = /iPhone|iPad|iPod|Android/i.test(navigator.userAgent);


  constructor(private _sanitizer: DomSanitizer, private window: Window){
  }
  ngOnInit() {
    if (this.videoId.length>0)
      this.init();
  }

  ngAfterViewInit() {

  }

  /* 2. Initialize method for YT IFrame API */
  init() {
    let tag = document.createElement('script');
    this.playerId = 'player' + UUID.UUID();
    tag.src = 'https://www.youtube.com/iframe_api';
    let firstScriptTag: any = document.getElementsByTagName('script')[0];
    firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

    /* 3. startVideo() will create an <iframe> (and YouTube player) after the API code downloads. */
    // @ts-ignore
    window['onYouTubeIframeAPIReady'] = () => this.startVideo();
  }

  startVideo() {
    this.reframed = false;
    // @ts-ignore
    this.player = new window['YT'].Player(this.playerId, {
      videoId: this.videoId,
      playerVars: {
        autoplay: 0,
        modestbranding: 1,
        controls: 1,
        disablekb: 1,
        rel: 0,
        showinfo: 0,
        fs: 0,
        playsinline: 1,
        iv_load_policy: 3
      },
      events: {
        'onStateChange': this.onPlayerStateChange.bind(this),
        'onError': this.onPlayerError.bind(this),
        'onReady': this.onPlayerReady.bind(this),
      }
    });
  }

  /* 4. It will be called when the Video Player is ready */
  onPlayerReady(event: any) {
    if (this.isRestricted) {
      // event.target.mute();
      event.target.playVideo();
    } else {
      event.target.playVideo();
    }
  }

  /* 5. API will call this function when Player State changes like PLAYING, PAUSED, ENDED */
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
      videoId: this.videoId,
      videoTimeInSecondsAtEvent: currentTime,
      eventType: "unstarted",
      chatbotSessionId: this.sessionId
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
        shouldEmmitEvent = true;
        break;
    }

    if (shouldEmmitEvent) {
      this.videoEventEmitter.emit(videoViewingEvent);
    }

  }

  cleanTime() {
    return Math.round(this.player.getCurrentTime())
  }

  onPlayerError(event: any) {
    switch (event.data) {
      case 2:
        // console.log('' + this.videoId)
        break;
      case 100:
        break;
      case 101 || 150:
        break;
    }
  }


}
