import {
  AfterViewInit, ChangeDetectorRef,
  Component,
  ElementRef,
  HostListener,
  Input,
  OnInit,
  QueryList,
  ViewChild,
  ViewChildren,
} from '@angular/core'
import {Subject} from 'rxjs'
import { fadeIn, fadeInOut } from '../animations'
import {ChatbotHttpApiService} from "../../service/chatbot-http-api.service";
import {ActivatedRoute} from "@angular/router";
import {environment} from "../../../environments/environment";
import {VideoViewingEvent} from "../../models/video-viewing-event.model";
import {VideoViewingLogService} from "../../service/video-viewing-log.service";

export interface MessageButton {
  title: string;
  profile: string;
  payload: string;
}

export interface YoutubeVideo {
  videoId: string;
  allowFastForward: boolean;
  mustWatchUntilEnd: boolean;
}

export interface ChatbotMessage {
  messageContentList: MessageContent[]
  buttons: MessageButton[];
}

export interface MessageContent {
  text?: string;
  userInput?: string;
  image?: string;
  youtubeVideo?: YoutubeVideo;
}

const rand = (max:any) => Math.floor(Math.random() * max)
const freeTextEntry = 'FREE_TEXT_ENTRY';


@Component({
  selector: 'chat-widget',
  templateUrl: './chat-widget.component.html',
  styleUrls: ['./chat-widget.component.css'],
  animations: [fadeInOut, fadeIn],
})
export class ChatWidgetComponent implements OnInit, AfterViewInit {
  @ViewChild('bottom') bottom?: ElementRef;
  @ViewChildren('buttonOption') chatButtons!: QueryList<ElementRef>;

  @Input() public theme: 'blue' | 'grey' | 'red' = 'blue'
  @Input() public sessionId?: string | null;
  public profiles?: string[] | undefined;
  public additionalParameters: string = '';
  @Input() public chatbotCoordinatorUrl?: string;
  public isLaunched: boolean = false;
  public launchInProgress: boolean = false;
  public initialIntent?: string;
  private botTypingCharactersPerSecond: number = 0;
  private readDelayCharactersPerSecond: number = 0;
  public label: string ='';
  public videoPlaying: boolean = false;
  public language: string = '';
  public selectedImage: any = null;
  public buttonsToShow: any;

  public botTyping: boolean = false;


  public _visible = false

  public get visible() {
    return this._visible
  }

  constructor(private chatbotApiService: ChatbotHttpApiService, private videoViewingLogService: VideoViewingLogService, private route: ActivatedRoute, private changeDetectorRef: ChangeDetectorRef) {
  }

  toggleImageSize(image: any) {
    this.selectedImage = this.selectedImage === image ? null : image;
  }

  @Input() public set visible(visible) {
    this._visible = visible
    if (this._visible) {
      setTimeout(() => {
        this.scrollToBottom()
        this.focusMessage()
      }, 0)
    }
  }

  public focus: any = new Subject()

  public operator = {
    name: 'Bot Operator',
    status: 'online',
    avatar: `https://randomuser.me/api/portraits/women/${rand(100)}.jpg`,
  }

  public client = {
    name: 'Guest User',
    status: 'online',
    avatar: `https://randomuser.me/api/portraits/men/${rand(100)}.jpg`,
  }

  public messages: any[] = [];

  public addMessage(from: any, messageContent: MessageContent, isRedbackground: boolean, type: 'received' | 'sent', datetime?: Date) {

    if (messageContent.text) {
      messageContent.text = this.convertMarkdownLinksToHtml(messageContent.text);
    }

    //check if we get a finished session message from the server.
    if (messageContent.text === '/end_chat' && type === 'received') {
      this.finishChatSession();
      return;
    }

    this.messages.unshift({
      from,
      messageContent,
      type,
      date: datetime ? datetime : new Date().getTime(),
      isRedbackground: isRedbackground
    });
    this.scrollToBottom();
  }

  convertMarkdownLinksToHtml(markdown: string): string {
    return markdown.replace(/\[([^\[]+)]\(([^)]+)\)/g, (match, title, url) => `<a href="${url}" target="_blank">${title}</a>`);
  }

  sessionNotReadyClick(){
    alert('Chatbot session not ready.');
  }

  @HostListener('window:initChatBotWidget', ['$event'])
  launchChatbotSession(eventsData: any) {
    const sessionId: string = eventsData.detail.sessionId;
    this.launchChatbotFromSessionId(sessionId);

  }

  finishChatSession() {

    let stringMessage: string;
    if (this.language === 'es')
      stringMessage = 'Ya está terminado este chat. Puede cerrar la ventana.';
    else
      stringMessage = 'This chat session is now finished. You can close this window.';

    let message: MessageContent = {
      text: stringMessage
    }

    this.addMessage(this.operator, message, true, 'received');
    this.operator.status = 'offline';
  }

  videoFinished(videoViewingEvent: VideoViewingEvent) {
    console.log("VideoFinihsed")
    if (videoViewingEvent.eventType === 'ended') {
      this.videoPlaying = false;
      console.log("VideoFinihsed");
    }


    //send message to server to indicate the video is done playing. We need, mediaId, youtubeVideoId, sessionId,
    this.saveVideoViewingEventLog(videoViewingEvent);
    console.log("Saved eventLog");
    this.changeDetectorRef.detectChanges();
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

  }

  launchChatbotFromSessionId(sessionId: string) {
    let launchUrl: string = this.chatbotCoordinatorUrl ? this.chatbotCoordinatorUrl : '';
    launchUrl +=  `${environment.apiUrl}` + "/coordinator/launch/" + sessionId;

    if (this.additionalParameters) {
      launchUrl +=  "?" + this.additionalParameters;
    }

    this.launchInProgress = true;

    this.clearConversation();
    this.chatbotApiService.launch(launchUrl).subscribe(
        {
          next: (result: any) => {
            this.isLaunched = true;
            this.sessionId = result.sessionId;
            if (result.transcript) {
              this.loadHistoryConversation(result.transcript);
            } else {
              this.initialIntent = result.initialIntent;
            }

            this.operator.avatar = result.chatbotDisplayAvatar;
            this.client.avatar = result.userDisplayAvatar;
            this.operator.name = result.chatbotDisplayName;
            this.client.name = result.userDisplayName;
            this.botTypingCharactersPerSecond = result.botTypingCharactersPerSecond;
            this.readDelayCharactersPerSecond = result.readDelayCharactersPerSecond;
            this.label = result.label;
            this.language = result.language;
            this.profiles = result.profile ? result.profile.split(",") : [];

            this.beginConversation();
          },
          error: (error: any) => {
            if (error.error && error.error.errorMessage) {
              alert(error.error.errorMessage);
            } else {
              alert("Error launching the chatbot.");
            }
          },
          complete: () => {
            this.launchInProgress = false;
          }
        });
  }

  loadHistoryConversation(transcript: any) {
    transcript.entries.forEach((entry: any, index: number) => {
      if (index === 0) {return;}//we don't process the very first element of the chat.
      let msgContent: MessageContent =  {
        // buttons: entry.content.buttons,
        text: entry.content.text,
        userInput: entry.source === "USER" ? entry.content.text : undefined,
        image: entry.content.image
      }
      this.buttonsToShow = entry.buttons ?
          entry.buttons.filter(
              (btn: MessageButton) => !btn.profile || this.isProfileAccepted(btn.profile)
          )
          :
          undefined;
      //entry.content = entry.content.replace("\n", "");
      if (entry.source === "USER") {
        this.addMessage(this.client, msgContent, false, "sent", new Date(entry.datetimeMillis) );
      } else {
        this.addMessage(this.operator, msgContent, false, "received", new Date(entry.datetimeMillis) );
      }
    });
  }

  @HostListener('window:stopChatBotWidget', ['$event'])
  cleanAndStopChatBotWidget(eventsData: any) {
    this.initialIntent = undefined;
    this.isLaunched = false;
    this.sessionId = undefined;
    this.clearConversation();
  }


  public isFreeTextEntry(msgButton: any): boolean {
    return msgButton.title === freeTextEntry;
  }

  public scrollToBottom() {
    if (this.bottom !== undefined) {
      this.bottom.nativeElement.scrollIntoView()
    }

    /*This is a hack to force fix font size of the buttons*/
    setTimeout(() => {
      this.fixButtonsFontSize();
      this.changeDetectorRef.detectChanges();
    }, 100);
  }

  public focusMessage() {
    this.focus.next(true)
  }

  ngOnInit() {
    if (location.pathname.indexOf('/chatapp') > -1 && this.route.snapshot.paramMap.get('sessionId')) {
      this.sessionId = this.route.snapshot.paramMap.get('sessionId');
      if (this.route.snapshot.paramMap.get('launchProfile')) {
        //this.launchProfile = this.route.snapshot.paramMap.get('launchProfile');
      }
    }

    this.route.queryParams
        .subscribe(params => {
          let entries: any[] = Object.entries(params);
          for (let i=0; i<entries.length; i++) {
            if (i > 0) {
              this.additionalParameters += "&";
            }
            this.additionalParameters += entries[i][0] + "=" + entries[i][1];
          }
        });


    if (this.sessionId) {
      this.launchChatbotFromSessionId(this.sessionId);
    }
  }

  ngAfterViewInit() {
  }

  beginConversation() {
    if (this.isLaunched) {
      setTimeout(() => this.visible = true, 1000)
      setTimeout(() => {
        if (this.initialIntent) {
          let chatBotData = {
            sender: this.sessionId,
            message: '/' + this.initialIntent
          }
          this.postMessageAndPrintBotResponse(chatBotData);
        } else {
          if (this.messages && this.messages.length > 0) {
            //send a message to the user (possibly using a snackbar that the session is restored) alert('It seems we are resuming a previous conversation. I will load it so you can see it.');
          }
          else {
            let messageContent: MessageContent = {
              text: 'Hi, how can we help you?'
            }
            this.addMessage(this.operator, messageContent, false,'received');
          }
        }
      }, 1500);
    }
  }

  clearConversation() {
    this.messages.splice(0, this.messages.length);
  }

  public toggleChat() {
    this.visible = !this.visible
  }

  public sendTypedMessage({message}: any) {
    if (message.trim() === '') {
      return;
    }

    let originalMessage: string = message.trim();

    let wrappedMessage: string = this.wrapMessageWithIntentIfNeeded(message);
    if (originalMessage !== wrappedMessage)
      this.sendMessage(wrappedMessage, originalMessage)
    else
      this.sendMessage(originalMessage);
  }

  private wrapMessageWithIntentIfNeeded(message: string): string {
    if (this.buttonsToShow && this.buttonsToShow.length > 0) {
      let freeTextEntryButton = this.buttonsToShow.find((button:any) => button.title === freeTextEntry);
      if (freeTextEntryButton && freeTextEntryButton.payload)
        return freeTextEntryButton.payload.replace(freeTextEntry, message);
    }
    return message;
  }

  private sendMessage( message: any, label?: any ) {
    let chatBotData = {
      sender: this.sessionId,
      message: message,
      label: label
    }

    let messageContent: MessageContent = {
      text: label ? label : message,
      userInput: message
    }
    this.addMessage(this.client, messageContent, false,'sent');

    this.postMessageAndPrintBotResponse(chatBotData);

  }

  isPayloadAlreadySent(messageButton: MessageButton): boolean {
    if (this.messages.find( message=> message.messageContent.userInput === messageButton.payload ))
      return true;
    else return false;
  }

  private postMessage(receivedMessage: MessageContent, isLastMessage:boolean, botTypingDelayMillis: number) {
    this.botTyping = true;
    this.changeDetectorRef.detectChanges();
    setTimeout(() => {
      this.addMessage(this.operator, receivedMessage, false, 'received');
      if (isLastMessage)
        this.botTyping = false;
    }, botTypingDelayMillis);
  }


  private isProfileAccepted (profileString: string) : boolean {
    let profilesAccepted: string[] = profileString.split('|');
    let foundArray: string | undefined = this.profiles?.find( p => {

      for (let i = 0; i < profilesAccepted.length; i++) {
        if (profilesAccepted[i] === p)
          return true;
      }
      return false;
    })

    if (foundArray && foundArray.length > 0)
      return true;
    return false;

  }


  private postMessageAndPrintBotResponse (chatBotData: any) {
    let url = this.chatbotCoordinatorUrl ? this.chatbotCoordinatorUrl : '';
    url += `${environment.apiUrl}`+'/chat/message';

    this.chatbotApiService.post(url, chatBotData).subscribe( (chatbotMessage:ChatbotMessage) => {
      let botTypingDelayMillis: number = 0;
      let previousMessageReadDelayMillis: number = 0;
      let accBotTypingDelayMillis: number = 0;
      let previousReceivedMessage: MessageContent | undefined;

      // let charactersPerSecond: number = this.botTypingCharactersPerSecond;
      let results = chatbotMessage.messageContentList;
      for (let i: number = 0; i < results.length; i++) {
        let result = results[i];
        let isLastMessage: boolean = i+1 === results.length;


        if (result.text !== null && result.text !== undefined) {
          this.buttonsToShow = chatbotMessage.buttons ?
              chatbotMessage.buttons.filter(
                  (btn: MessageButton) => !btn.profile || this.isProfileAccepted(btn.profile)
              )
              :
              undefined;
          let receivedMessage: MessageContent = {
            text: result.text,
            image: result.image ? result.image : undefined,
          };

          botTypingDelayMillis = receivedMessage.text ? this.computeBotTypingDelayMillis(receivedMessage.text.length) : 0;
          previousMessageReadDelayMillis = previousReceivedMessage && previousReceivedMessage.text ? this.computeReadDelayMillis(previousReceivedMessage.text.length) : 0;
          accBotTypingDelayMillis += (botTypingDelayMillis + previousMessageReadDelayMillis);

          if (result.youtubeVideo) {
            receivedMessage.youtubeVideo = result.youtubeVideo,
            this.videoPlaying = true;
          }



          this.postMessage(receivedMessage, isLastMessage, accBotTypingDelayMillis);
          previousReceivedMessage = receivedMessage;

        // } else if (result.custom && result.custom.youtubeVideo) {
        //   let youtubeVideo: any = result.custom.youtubeVideo;
        //
        //   let receivedMessage: MessageContent = {
        //     text: youtubeVideo.text,
        //     youtubeVideo: {
        //       videoId: youtubeVideo.videoId,
        //       allowFastForward: youtubeVideo.allowFastForward,
        //       mustWatchUntilEnd: youtubeVideo.mustWatchUntilEnd
        //     }
        //
        //   };
        //   this.videoPlaying = true;
        //
        //   this.postMessage(receivedMessage, isLastMessage, accBotTypingDelayMillis);
        //   previousReceivedMessage = receivedMessage;
        }

      }
    });
  }

  computeBotTypingDelayMillis(messageLength: number): number {
    let charactersPerSecond: number = this.botTypingCharactersPerSecond;
    let waitDelay: number = charactersPerSecond === 0 ? 0 : ((messageLength / charactersPerSecond) * 1000);
    return waitDelay;
  }

  computeReadDelayMillis(messageLength: number): number {
    let charactersPerSecond: number = this.readDelayCharactersPerSecond;
    let waitDelay: number = charactersPerSecond === 0 ? 0 : ((messageLength / charactersPerSecond) * 1000);
    return waitDelay;
  }


  inputDisabled(): boolean {
    let firstMessage = this.messages[0];
    if (this.botTyping || this.operator.status !== 'online')
      return true;
    if (firstMessage?.messageContent?.buttons && firstMessage?.messageContent?.buttons.length > 0) {
      let freeTextEntryButton = firstMessage.messageContent.buttons.find ((button:any) => button.title === freeTextEntry);
      if (freeTextEntryButton)
        return false;
      return true;
    }
    return false;
  }

  messageButtonClick(messageButton: MessageButton) {
    this.sendMessage(messageButton.payload, messageButton.title);
  }

  @HostListener('window:resize', ['$event'])
  onResize(event:any) {
    this.fixButtonsFontSize()
  }

  @HostListener('window:load', ['$event'])
  onLoad(event:any) {
    this.fixButtonsFontSize()
  }

  fixButtonsFontSize() {
    this.chatButtons.forEach( cb => {
        let el: HTMLElement = cb.nativeElement;
        el.style.fontSize ='large';

        let numericFontSize: number = 25;
        while (this.isOverflow(el)) {
          el.style.fontSize = numericFontSize + 'px';
          numericFontSize--;
          if (numericFontSize === 4)
            break;
        }
    });
  }

  isOverflow(el: HTMLElement): boolean {
    let isOverflowing = el.clientWidth < el.scrollWidth
        || el.clientHeight < el.scrollHeight;
    return isOverflowing;
  }

  @HostListener('document:keypress', ['$event'])
  handleKeyboardEvent(event: KeyboardEvent) {
    if (event.key === '/') {
      this.focusMessage()
    }
    if (event.key === '?' && !this._visible) {
      this.toggleChat()
    }
  }

  protected readonly environment = environment;
}
