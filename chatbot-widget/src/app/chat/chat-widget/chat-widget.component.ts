import { Component, ElementRef, HostListener, Input, OnInit, ViewChild } from '@angular/core'
import { Subject } from 'rxjs'
import { fadeIn, fadeInOut } from '../animations'
import {ChatbotHttpApiService} from "../../services/chatbot-http-api.service";
import {first} from "rxjs/operators";

export interface MessageButton {
  title: string;
  payload: string;
}

export interface MessageContent {
  text: string;
  buttons?: MessageButton[];
}

const rand = max => Math.floor(Math.random() * max)
const freeTextEntry = 'FREE_TEXT_ENTRY';


@Component({
  selector: 'chat-widget',
  templateUrl: './chat-widget.component.html',
  styleUrls: ['./chat-widget.component.css'],
  animations: [fadeInOut, fadeIn],
})
export class ChatWidgetComponent implements OnInit {
  @ViewChild('bottom') bottom: ElementRef
  @Input() public theme: 'blue' | 'grey' | 'red' = 'blue'
  @Input() public sessionId: string;
  @Input() public initialIntent: string;
  @Input() public chatServerUrl: string;

  public botTyping: boolean = false;

  public _visible = false

  public get visible() {
    return this._visible
  }

  constructor(private chatbotApiService: ChatbotHttpApiService) {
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

  public focus = new Subject()

  public operator = {
    name: 'Operator',
    status: 'online',
    avatar: `https://randomuser.me/api/portraits/women/${rand(100)}.jpg`,
  }

  public client = {
    name: 'Guest User',
    status: 'online',
    avatar: `https://randomuser.me/api/portraits/men/${rand(100)}.jpg`,
  }

  public messages = []

  public addMessage(from, messageContent: MessageContent, type: 'received' | 'sent') {
    this.messages.unshift({
      from,
      messageContent,
      type,
      date: new Date().getTime(),
    })
    this.scrollToBottom()
  }

  sessionNotReadyClick(){
    alert('Chatbot session not ready.');
  }

  @HostListener('window:initChatBotWidget', ['$event'])
  initChatBotWidget(eventsData: any) {
    this.initialIntent = eventsData.detail.initialIntent;
    this.chatServerUrl = eventsData.detail.rasaServerUrl;
    this.sessionId = eventsData.detail.sessionId;
    this.beginConversation();
  }


  @HostListener('window:stopChatBotWidget', ['$event'])
  cleanAndStopChatBotWidget(eventsData: any) {
    this.initialIntent = null;
    this.chatServerUrl = null;
    this.sessionId = null;
    this.clearConversation();
  }


  public isFreeTextEntry(msgButton): boolean {
    return msgButton.title === freeTextEntry;
  }

  public scrollToBottom() {
    if (this.bottom !== undefined) {
      this.bottom.nativeElement.scrollIntoView()
    }
  }

  public focusMessage() {
    this.focus.next(true)
  }

  ngOnInit() {
    this.beginConversation();
  }

  beginConversation() {
    if (this.chatServerUrl) {
      setTimeout(() => this.visible = true, 1000)
      setTimeout(() => {
        if (this.initialIntent) {
          let chatBotData = {
            sender: this.sessionId,
            message: '/' + this.initialIntent
          }
          this.postMessageAndPrintBotResponse(chatBotData);
        } else {
          let messageContent: MessageContent = {
            text: 'Hi, how can we help you?'
          }
          this.addMessage(this.operator, messageContent, 'received');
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

  public sendTypedMessage({message}) {
    if (message.trim() === '') {
      return;
    }

    let originalMessage: string = message.trim();

    //check if there's a free text option, then we wrap it with a intent/payload
    let wrappedMessage: string = this.wrapMessageWithIntentIfNeeded(message);
    if (originalMessage !== wrappedMessage)
      this.sendMessage(wrappedMessage, originalMessage)
    else
      this.sendMessage(originalMessage);
  }

  private wrapMessageWithIntentIfNeeded(message: string): string {
    let firstMessage = this.messages[0];
    if (firstMessage?.messageContent?.buttons && firstMessage?.messageContent?.buttons.length > 0) {
      let freeTextEntryButton = firstMessage.messageContent.buttons.find(button => button.title === freeTextEntry);
      if (freeTextEntryButton)
        return freeTextEntryButton.payload.replace(freeTextEntry, message);
    }
    return message;
  }

  private sendMessage( message, label? ) {
    let chatBotData = {
      sender: this.sessionId,
      message: message
    }

    let messageContent: MessageContent = {
      text: label ? label : message
    }
    this.addMessage(this.client, messageContent, 'sent');

    this.postMessageAndPrintBotResponse(chatBotData);
    // this.chatbotApiService.post(this.chatServerUrl, chatBotData).subscribe( results => {
    //   let previousWaitTimeMs: number = 0;
    //   let charactersPerSecond: number = 20;
    //   for (let i: number = 0; i < results.length; i++) {
    //     let result = results[i];
    //     let receivedMessage: MessageContent = {
    //       text: result.text,
    //       buttons: result.buttons
    //     };
    //
    //     previousWaitTimeMs = previousWaitTimeMs + ((receivedMessage.text.length / charactersPerSecond) * 1000);
    //     this.botTyping = true;
    //     setTimeout(() => {
    //       this.addMessage(this.operator, receivedMessage, 'received');
    //       if (i === results.length - 1)
    //         this.botTyping = false;
    //     }, previousWaitTimeMs);
    //   }
    // });
  }


  private postMessageAndPrintBotResponse (chatBotData: any) {
    this.chatbotApiService.post(this.chatServerUrl, chatBotData).subscribe( results => {
      let previousWaitTimeMs: number = 0;
      let charactersPerSecond: number = 20;
      for (let i: number = 0; i < results.length; i++) {
        let result = results[i];
        let receivedMessage: MessageContent = {
          text: result.text,
          buttons: result.buttons
        };

        previousWaitTimeMs = previousWaitTimeMs + ((receivedMessage.text.length / charactersPerSecond) * 1000);
        this.botTyping = true;
        setTimeout(() => {
          this.addMessage(this.operator, receivedMessage, 'received');
          if (i === results.length - 1)
            this.botTyping = false;
        }, previousWaitTimeMs);
      }
    });
  }



  inputDisabled(): boolean {
    let firstMessage = this.messages[0];
    if (this.botTyping)
      return true;
    if (firstMessage?.messageContent?.buttons && firstMessage?.messageContent?.buttons.length > 0) {
      let freeTextEntryButton = firstMessage.messageContent.buttons.find (button => button.title === freeTextEntry);
      if (freeTextEntryButton)
        return false;
      return true;
    }
    return false;
  }

  messageButtonClick(messageButton: MessageButton) {
    this.sendMessage(messageButton.payload, messageButton.title);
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

}
