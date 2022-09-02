import { Component, ElementRef, HostListener, Input, OnInit, ViewChild } from '@angular/core'
import { Subject } from 'rxjs'
import { fadeIn, fadeInOut } from '../animations'
import {ChatbotHttpApiService} from "../../service/chatbot-http-api.service";
import {ActivatedRoute} from "@angular/router";

export interface MessageButton {
  title: string;
  payload: string;
}

export interface MessageContent {
  text: string;
  buttons?: MessageButton[];
}

const rand = (max:any) => Math.floor(Math.random() * max)
const freeTextEntry = 'FREE_TEXT_ENTRY';


@Component({
  selector: 'chat-widget',
  templateUrl: './chat-widget.component.html',
  styleUrls: ['./chat-widget.component.css'],
  animations: [fadeInOut, fadeIn],
})
export class ChatWidgetComponent implements OnInit {
  @ViewChild('bottom') bottom?: ElementRef
  @Input() public theme: 'blue' | 'grey' | 'red' = 'blue'
  @Input() public sessionId?: string | null;
  @Input() public chatbotCoordinatorUrl?: string;
  @Input() public chatbotAvatarImageUrl?: string;
  @Input() public userAvatarImageUrl?: string;
  public isLaunched: boolean = false;
  public initialIntent?: string;

  public botTyping: boolean = false;

  public _visible = false

  public get visible() {
    return this._visible
  }

  constructor(private chatbotApiService: ChatbotHttpApiService, private route: ActivatedRoute) {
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

  public addMessage(from: any, messageContent: MessageContent, type: 'received' | 'sent', datetime?: Date) {
    this.messages.unshift({
      from,
      messageContent,
      type,
      date: datetime ? datetime : new Date().getTime(),
    })
    this.scrollToBottom()
  }

  sessionNotReadyClick(){
    alert('Chatbot session not ready.');
  }

  @HostListener('window:initChatBotWidget', ['$event'])
  launchChatbotSession(eventsData: any) {
    const sessionId: string = eventsData.detail.sessionId;
    this.launchChatbotFromSessionId(sessionId);

  }

  launchChatbotFromSessionId(sessionId: string) {
    // if (!this.chatbotCoordinatorUrl) {
    //   console.log('No coordinator URL ');
    //   return;
    // }
    let launchUrl: string = this.chatbotCoordinatorUrl ? this.chatbotCoordinatorUrl : '';
    launchUrl += "/coordinator/launch/" + sessionId;
    console.log('launch URL: ' + launchUrl);
    console.log('bot avatar URL: ' + this.chatbotAvatarImageUrl);
    console.log('user avatar URL: ' + this.userAvatarImageUrl);

    if (this.chatbotAvatarImageUrl && this.chatbotAvatarImageUrl.length)
      this.operator.avatar = this.chatbotAvatarImageUrl;
    else {
      this.operator.avatar = "data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCA0OCA0OCI+PGRlZnM+PHN0eWxlPi5jbHMtMXtmaWxsOiM0MmE1ZjU7fS5jbHMtMntmaWxsOiM0MjQyNDI7fTwvc3R5bGU+PC9kZWZzPjx0aXRsZT5Cb3QgQXNzaXN0YW50PC90aXRsZT48ZyBpZD0iQm90X0Fzc2lzdGFudCIgZGF0YS1uYW1lPSJCb3QgQXNzaXN0YW50Ij48cGF0aCBjbGFzcz0iY2xzLTEiIGQ9Ik0yNCw0MWExLDEsMCwwLDAsMCwyQTEsMSwwLDAsMCwyNCw0MVoiLz48cGF0aCBjbGFzcz0iY2xzLTEiIGQ9Ik0zMy44MywzNkgxNC4xN2EyLDIsMCwwLDAtMiwyLjE3TDEzLDQ4SDM1bC44Mi05LjgzQTIsMiwwLDAsMCwzMy44MywzNlpNMjQsNDVhMywzLDAsMSwxLDMtM0EzLDMsMCwwLDEsMjQsNDVaIi8+PHBhdGggY2xhc3M9ImNscy0xIiBkPSJNMTEsMTVWMjVIOWEyLDIsMCwwLDEtMi0yVjE3YTIsMiwwLDAsMSwyLTJaIi8+PHBhdGggY2xhc3M9ImNscy0xIiBkPSJNNDEsMTd2NmEyLDIsMCwwLDEtMiwySDM3VjE1aDJBMiwyLDAsMCwxLDQxLDE3WiIvPjxwYXRoIGNsYXNzPSJjbHMtMSIgZD0iTTMyLDE0SDE2YTIsMiwwLDAsMC0yLDJ2OGEyLDIsMCwwLDAsMiwySDMyYTIsMiwwLDAsMCwyLTJWMTZBMiwyLDAsMCwwLDMyLDE0Wk0xOSwyMGEyLDIsMCwxLDEsMi0yQTIsMiwwLDAsMSwxOSwyMFptNyw0SDIyYTEsMSwwLDAsMSwwLTJoNEExLDEsMCwwLDEsMjYsMjRabTMtNGEyLDIsMCwxLDEsMi0yQTIsMiwwLDAsMSwyOSwyMFoiLz48cGF0aCBjbGFzcz0iY2xzLTIiIGQ9Ik00Mi4xOSwzNS40N2E1LDUsMCwwLDAtMy40Ny00LjQxbC00LjE2LTEuMzNBNSw1LDAsMCwwLDM4LDI1VjE1YTUsNSwwLDAsMC00LTQuOVY1LjIyYTMsMywwLDEsMC00LjQtLjQ0TDI4LjIzLDEwSDE5Ljc3TDE4LjQsNC43OGEzLDMsMCwxLDAtNC40LjQ0VjEwLjFBNSw1LDAsMCwwLDEwLDE1VjI1YTUsNSwwLDAsMCwzLjQ0LDQuNzNMOS4yNywzMS4wNmE1LDUsMCwwLDAtMy40Niw0LjQxTDUsNDYuOTNBMSwxLDAsMCwwLDYsNDhoNWwtLjE2LTJINy4wN2wuNzQtMTAuMzlBMywzLDAsMCwxLDkuODgsMzNsOC40MS0yLjY5Ljc0LDNBMSwxLDAsMCwwLDIwLDM0aDhhMSwxLDAsMCwwLDEtLjc2bC43NC0zTDM4LjExLDMzYTMsMywwLDAsMSwyLjA4LDIuNjRMNDAuOTMsNDZIMzcuMTdMMzcsNDhjNS40NiwwLDUuMzEuMTEsNS43Mi0uMzJTNDMuMDcsNDcuODksNDIuMTksMzUuNDdaTTMyLDJhMSwxLDAsMCwxLDAsMkExLDEsMCwwLDEsMzIsMlptLS42NCwzLjkzQTMuMzksMy4zOSwwLDAsMCwzMiw2djRIMzAuM1pNMTYsMmExLDEsMCwwLDEsMCwyQTEsMSwwLDAsMSwxNiwyWm0xLjcsOEgxNlY2YTMuMzksMy4zOSwwLDAsMCwuNjQtLjA3Wm05LjUyLDIySDIwLjc4bC0uNS0yaDcuNDRaTTE1LDI4YTMsMywwLDAsMS0zLTNWMTVhMywzLDAsMCwxLDMtM0gzM2EzLDMsMCwwLDEsMywzVjI1YTMsMywwLDAsMS0zLDNaIi8+PC9nPjwvc3ZnPg==";
    }

    if (this.userAvatarImageUrl && this.userAvatarImageUrl.length)
      this.client.avatar = this.userAvatarImageUrl;
    else {
      this.client.avatar = 'data:image/svg+xml;base64,PHN2ZyB2ZXJzaW9uPSIxLjAiIGlkPSJMYXllcl8xIiB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHhtbG5zOnhsaW5rPSJodHRwOi8vd3d3LnczLm9yZy8xOTk5L3hsaW5rIiB4PSIwcHgiIHk9IjBweCIKCSB3aWR0aD0iMTAwcHgiIGhlaWdodD0iMTAwcHgiIHZpZXdCb3g9IjAgMCAxMDAgMTAwIiBlbmFibGUtYmFja2dyb3VuZD0ibmV3IDAgMCAxMDAgMTAwIiB4bWw6c3BhY2U9InByZXNlcnZlIj4KPHBhdGggZD0iTTUwLDEwYy0xMC43OTQsMC0xOC4xNzcsOC43MTEtMTYuNDAzLDE5LjM2MmwyLjY4NiwxNi4xMzNjMS4wNjgsNi4zOTQsNy4yNCwxMS42MjEsMTMuNzE4LDExLjYyMQoJYzYuNDgxLDAsMTIuNjQ5LTUuMjI4LDEzLjcxNC0xMS42MjFsMi42ODktMTYuMTMzQzY4LjE4MSwxOC43MTEsNjAuNzk4LDEwLDUwLDEweiBNNTkuODI3LDI4LjI2OWwtMi42ODgsMTYuMTMzCgljLTAuNTI3LDMuMTY0LTMuOTI5LDYuMDQ4LTcuMTM5LDYuMDQ4cy02LjYxMS0yLjg4NC03LjE0Mi02LjA1NWwtMi42ODYtMTYuMTI2Yy0wLjUzMS0zLjE4NywwLjE3OS02LjEyNiwxLjk5OC04LjI3NQoJYzEuODItMi4xNDUsNC42LTMuMzI3LDcuODI5LTMuMzI3czYuMDEzLDEuMTgyLDcuODMyLDMuMzNDNTkuNjQ4LDIyLjE0Miw2MC4zNTgsMjUuMDgyLDU5LjgyNywyOC4yNjl6Ii8+CjxwYXRoIGQ9Ik04My42NzUsNjQuNTU4bC0xOS42NjgtNi41NTZjLTMuNzYsMy41MzUtOC43MzYsNS43ODEtMTQuMDA3LDUuNzgxcy0xMC4yNDctMi4yNDYtMTQuMDA3LTUuNzgxbC0xOS42NjgsNi41NTYKCUMxMi44NDUsNjUuNzE3LDEwLDY5LjY2OCwxMCw3My4zMzRWOTBoODBWNzMuMzM0QzkwLDY5LjY2OCw4Ny4xNTUsNjUuNzE3LDgzLjY3NSw2NC41NTh6IE04My4zMzMsODMuMzM0SDE2LjY2N3YtMTAKCWMwLTAuODAxLDEuMDA5LTIuMjAxLDEuNzcxLTIuNDU1bDE2LjIwMS01LjM5NmM0LjU4MywzLjIyMyw5LjkxMiw0Ljk2NywxNS4zNjEsNC45NjdjNS40NDYsMCwxMC43NzgtMS43NDQsMTUuMzYxLTQuOTY3CglsMTYuMjA0LDUuMzk2YzAuNzU5LDAuMjU0LDEuNzY4LDEuNjU0LDEuNzY4LDIuNDU1VjgzLjMzNHoiLz4KPC9zdmc+';
    }



    this.clearConversation();
    this.chatbotApiService.launch(launchUrl).subscribe(
        {
          next: (result: any) => {
            this.isLaunched = true;
            this.sessionId = sessionId;
            if (result.transcript) {
              this.loadHistoryConversation(result.transcript);
            } else {
              this.initialIntent = result.initialIntent;
            }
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
          }
        });
  }

  loadHistoryConversation(transcript: any) {
    transcript.entries.forEach((entry: any) => {
      let msgContent: MessageContent =  {
        buttons: entry.content.buttons,
        text: entry.content.text
      }
      //entry.content = entry.content.replace("\n", "");
      if (entry.source === "USER") {
        this.addMessage(this.client, msgContent, "sent", new Date(entry.datetimeMillis) );
      } else {
        this.addMessage(this.operator, msgContent, "received", new Date(entry.datetimeMillis) );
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
  }

  public focusMessage() {
    this.focus.next(true)
  }

  ngOnInit() {
    if (location.pathname.startsWith('/chatapp') && this.route.snapshot.paramMap.get('sessionId')) {
      this.sessionId = this.route.snapshot.paramMap.get('sessionId');
    }

    if (this.sessionId) {
      this.launchChatbotFromSessionId(this.sessionId);
    }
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
            //send a message to the user (possibily using a snackbar that the session is restored) alert('It seems we are resuming a previous conversation. I will load it so you can see it.');
          }
          else {
            let messageContent: MessageContent = {
              text: 'Hi, how can we help you?'
            }
            this.addMessage(this.operator, messageContent, 'received');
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
      let freeTextEntryButton = firstMessage.messageContent.buttons.find((button:any) => button.title === freeTextEntry);
      if (freeTextEntryButton)
        return freeTextEntryButton.payload.replace(freeTextEntry, message);
    }
    return message;
  }

  private sendMessage( message: any, label?: any ) {
    let chatBotData = {
      sender: this.sessionId,
      message: message
    }

    let messageContent: MessageContent = {
      text: label ? label : message
    }
    this.addMessage(this.client, messageContent, 'sent');

    this.postMessageAndPrintBotResponse(chatBotData);

  }


  private postMessageAndPrintBotResponse (chatBotData: any) {
    let url = this.chatbotCoordinatorUrl ? this.chatbotCoordinatorUrl : '';
    url += '/proxy/webhooks/rest/webhook';
    this.chatbotApiService.post(url, chatBotData).subscribe( (results:any) => {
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
