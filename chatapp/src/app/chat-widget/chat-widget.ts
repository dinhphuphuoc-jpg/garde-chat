import {
  ChangeDetectorRef,
  Component,
  ElementRef,
  HostListener,
  Input,
  QueryList,
  ViewChild,
  ViewChildren
} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {ChatbotHttpApiService} from '../service/chatbot-http-api-service';
import {environment} from "../../environments/environment";
import {Subject} from 'rxjs';
import {MatDialog, MatDialogRef} from "@angular/material/dialog";
import {YoutubeDialog} from '../youtube-dialog/youtube-dialog';
import {DatePipe, NgClass} from '@angular/common';
import {ChatAvatarComponent} from '../chat-avatar/chat-avatar';
import {BotTyping} from '../bot-typing/bot-typing';
import {MarkdownComponent, MarkdownModule} from 'ngx-markdown';
import {ChatViewMedia} from '../chat-view-media/chat-view-media';
import {ChatInput} from '../chat-input/chat-input';
import {SharedMaterialModule} from '../shared-material.module';
import "emoji-toolkit";
import {MatIconModule} from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import {MatTooltipModule} from '@angular/material/tooltip';
import {Title} from '@angular/platform-browser';

export interface MessageButton {
  title: string;
  profile: string;
  payload: string;
  dataSlotOptionPayloadList?: Map<string, any>;
  localPause? : boolean;
}

export interface YoutubeVideo {
  videoId: string;
  allowFastForward: boolean;
  mustWatchUntilEnd: boolean;
}

export interface ChatbotMessage {
  messageContentList: MessageContent[]
  buttons: MessageButton[];
  allowFreeText?: boolean;
}

export interface MessageContent {
  text?: string;
  userInput?: string;
  image?: string;
  youtubeVideo?: YoutubeVideo;
  pauseText?: string;
}

const rand = (max:any) => Math.floor(Math.random() * max)



@Component({
  selector: 'chat-widget',
  standalone: true,
  providers: [Title],
  imports: [
    NgClass,
    SharedMaterialModule,
    ChatAvatarComponent,
    BotTyping,
    MarkdownComponent,
    ChatViewMedia,
    ChatInput,
    DatePipe,
    MarkdownModule,
    MatIconModule,
    MatButtonModule,
    MatTooltipModule,
  ],
  templateUrl: './chat-widget.html',
  styleUrl: './chat-widget.scss',
  // animations: [fadeInOut, fadeIn],
})
export class ChatWidget {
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

  public language: string = '';
  public selectedImage: any = null;
  public buttonsToShow: any;
  public videosPlayedMap: Map<string, boolean> = new Map();
  public botTyping: boolean = false;
  private chatbotMessageToRenderQueue: ChatbotMessage[] = [];
  private allowFreeText: boolean = false;
  private queryParams: any = {};

  public _visible = false

  public get visible() {
    return this._visible
  }

  constructor(private chatbotApiService: ChatbotHttpApiService,
              private dialog: MatDialog,
              private route: ActivatedRoute,
              private router: Router,
              private titleService: Title,
              private changeDetectorRef: ChangeDetectorRef) {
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

    if (messageContent.youtubeVideo) {
      this.videosPlayedMap.set(messageContent.youtubeVideo.videoId, false);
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
          this.titleService.setTitle(result.label);
          this.sessionId = result.sessionId;
          if (result.transcript) {
            this.loadHistoryConversation(result.transcript);
            //setAllVideosWhtched();
            this.videosPlayedMap.forEach((value, key) => {this.videosPlayedMap.set(key, true);})
          } else {
            this.initialIntent = result.initialIntent;
          }

          //setAllVideosWhtched(); we will update this so we can get the list of played videos from launch of the session.
          this.videosPlayedMap.forEach((value, key) => {this.videosPlayedMap.set(key, true);})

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

  public allVideosPlayed(): boolean {
    for (const value of this.videosPlayedMap.values()) {
      if (!value) {
        return false; // Exit early if a video is not played
      }
    }
    return true; // All videos have been played
  }

  public isVideoAlreadyPlayed(youtubeVideo: YoutubeVideo): boolean {
    return this.videosPlayedMap.get(youtubeVideo.videoId) === true;
  }



  loadHistoryConversation(transcript: any) {
    transcript.entries.forEach((entry: any, index: number) => {
      if (index === 0) {return;}//we don't process the very first element of the chat.
      let msgContent: MessageContent =  {
        // buttons: entry.content.buttons,
        text: entry.content.text,
        userInput: entry.source === "USER" ? entry.content.text : undefined,
        image: entry.content.image,
        youtubeVideo: entry.content.youtubeVideo ? entry.content.youtubeVideo : undefined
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

  public openYoutubeDialog(index: number, youtubeVideos: YoutubeVideo[] | YoutubeVideo ) {
    let youtubeVideo: YoutubeVideo = Array.isArray(youtubeVideos)? youtubeVideos[index] : youtubeVideos;
    const videoAlreadyPlayed: boolean = this.videosPlayedMap.get(youtubeVideo.videoId) !== undefined ? this.videosPlayedMap.get(youtubeVideo.videoId) === true : false;
    const dialogRef: MatDialogRef<YoutubeDialog> = this.dialog.open(YoutubeDialog, {
      data: {
        chatbotSessionId: this.sessionId,
        youtubeVideoId: youtubeVideo.videoId,
        enforceWatchUntilEnd: videoAlreadyPlayed ? false : youtubeVideo.mustWatchUntilEnd, // or false
        canFastForward: youtubeVideo.allowFastForward, // or true
      },
      panelClass: 'youtube-dialog', // Custom class for full screen styling
      width: '100vw',
      height: '100vh',
      maxWidth: '100vw', // Explicitly set max width
      maxHeight: '100vh', // Explicitly set max height
      hasBackdrop: true,  // Optional to keep backdrop
      backdropClass: 'transparent-backdrop' // Optional class for a transparent backdrop


    });

    dialogRef.afterClosed().subscribe(() => {
      this.videosPlayedMap.set(youtubeVideo.videoId, true);
      if (Array.isArray(youtubeVideos) && index+1 < youtubeVideos.length) {
        this.openYoutubeDialog(index+1, youtubeVideos);
      }
    });
  }

  ngOnInit() {
    // const lastIndex = location.pathname.lastIndexOf('/');
    // if (lastIndex > -1) {
    //   this.sessionId = location.pathname.substring(lastIndex+1);
    // }

    // Get the sessionId from route parameters
    this.sessionId = this.route.snapshot.paramMap.get('sessionId') || '';

    console.log("Inside the INIT: ");
    this.route.queryParams
      .subscribe(params => {
        let entries: any[] = Object.entries(params);
        for (let i=0; i<entries.length; i++) {
          if (i > 0) {
            this.additionalParameters += "&";
          }
          this.additionalParameters += entries[i][0] + "=" + entries[i][1];
        }
        if (this.sessionId && this.sessionId !== '') {
          console.log("launching bot sessionId: " + this.sessionId);
          this.launchChatbotFromSessionId(this.sessionId);
        }

      });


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

    // let wrappedMessage: string = this.wrapMessageWithIntentIfNeeded(message);
    // if (originalMessage !== wrappedMessage)
    //   this.sendMessage(wrappedMessage, originalMessage)
    // else
    this.sendMessage(originalMessage);
  }

  // private wrapMessageWithIntentIfNeeded(message: string): string {
  //   if (this.buttonsToShow && this.buttonsToShow.length > 0) {
  //     let freeTextEntryButton = this.buttonsToShow.find((button:any) => button.title === freeTextEntry);
  //     if (freeTextEntryButton && freeTextEntryButton.payload)
  //       return freeTextEntryButton.payload.replace(freeTextEntry, message);
  //   }
  //   return message;
  // }

  private sendMessage( message: any, label?: any, data?: Map<string, any> ) {
    let chatBotData = {
      sender: this.sessionId,
      message: message,
      label: label,
      data: data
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


  private renderChatbotMessageNextItemOnQueue() {
    let chatbotMessage: ChatbotMessage | any = this.chatbotMessageToRenderQueue.shift();
    if (!chatbotMessage) {
      return;
    }
    let botTypingDelayMillis: number = 0;
    let previousMessageReadDelayMillis: number = 0;
    let accBotTypingDelayMillis: number = 0;
    let previousReceivedMessage: MessageContent | undefined;

    // let charactersPerSecond: number = this.botTypingCharactersPerSecond;
    let results = chatbotMessage.messageContentList;
    let videosToPlay: YoutubeVideo[] = [];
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
          receivedMessage.youtubeVideo = result.youtubeVideo;
          videosToPlay.push(result.youtubeVideo);
        }
        this.postMessage(receivedMessage, isLastMessage, accBotTypingDelayMillis);
        previousReceivedMessage = receivedMessage;

      }

    }
    if (videosToPlay.length > 0) {
      this.openYoutubeDialog(0, videosToPlay);
    }
  }


  private postMessageAndPrintBotResponse (chatBotData: any) {
    let url = this.chatbotCoordinatorUrl ? this.chatbotCoordinatorUrl : '';
    url += `${environment.apiUrl}`+'/chat/message';


    this.chatbotApiService.post(url, chatBotData).subscribe( {
      next: (chatbotMessage: ChatbotMessage) => {
        this.prepareChatbotMessageQueueBasedOnUserPauses(chatbotMessage);
        this.renderChatbotMessageNextItemOnQueue();
        this.allowFreeText = !!chatbotMessage.allowFreeText;
      },
      error: (error: any) => {},
      complete: () => {

      }} );
  }


  /**
   * Prepares a queue of chatbot message objects based on user-defined pauses within the message content.
   * Splits the chatbot message into smaller segments whenever a pause text is encountered
   * and creates corresponding button interactions.
   *
   * @param {ChatbotMessage} chatbotMessage - The chatbot message object to be processed, containing the content list and buttons.
   * @return {void} - This method does not return any value but populates the chatbotMessageToRenderQueue property.
   */
  prepareChatbotMessageQueueBasedOnUserPauses(chatbotMessage: ChatbotMessage) {

    let messageContentList: MessageContent[] = [];
    for(let i: number = 0; i < chatbotMessage.messageContentList.length; i++) {
      let messageContent: MessageContent = chatbotMessage.messageContentList[i];
      if (messageContent.pauseText) {
        const messageButton: MessageButton = {
          title: messageContent.pauseText,
          profile: '',
          payload: '',
          localPause: true
        }
        const messageButtonSingle: MessageButton[] = [messageButton];
        this.chatbotMessageToRenderQueue.push({
          messageContentList: messageContentList,
          buttons: messageButtonSingle,
        });
        messageContentList = [];
      }
      messageContentList.push(messageContent);
    }

    this.chatbotMessageToRenderQueue.push(
      {
        messageContentList: messageContentList,
        buttons: chatbotMessage.buttons,
      }
    );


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
    if (this.chatbotMessageToRenderQueue.length > 0) {
      return true;
    }

    // let firstMessage = this.messages[0];
    if (this.botTyping || this.operator.status !== 'online')
      return true;
    if (!!!this.allowFreeText) {
      return true;
    }
    return false;
  }

  messageButtonClick(messageButton: MessageButton) {
    if (messageButton.localPause) {
      this.renderChatbotMessageNextItemOnQueue();
      return;
    }

    this.sendMessage(messageButton.payload, messageButton.title, messageButton.dataSlotOptionPayloadList);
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

