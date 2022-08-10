import {Component, HostListener, OnInit} from '@angular/core'
import {ChatbotHttpApiService} from "./services/chatbot-http-api.service";

declare var initChatBotWidget: Function;
// declare var stopChatBotWidget: Function;
declare var launchChatbotWidget: Function;

@Component({
  selector: 'app-root',
  template: `
    <chat-config [(theme)]="theme"></chat-config>
    <chat-widget [theme]="theme"
                 [sessionId]="sessionId"
                 [chatbotCoordinatorUrl]="chatbotCoordinatorUrl"
                 [chatbotAvatarImageUrl]="chatbotAvatarImageUrl"
                 [userAvatarImageUrl]="userAvatarImageUrl"
    ></chat-widget>
    <div>
      <!--      <button *ngIf="!sessionId" (click)="registerButtonClick()">Register Demo session</button>-->
      <!--      <button *ngIf="sessionId && !coordinatorUrl" (click)="launchButtonClick()">Launch button</button>-->
      <!--      <button *ngIf="coordinatorUrl" (click)="restartButtonClick()">Restart</button>-->

      <!--      <button (click)="initShortcutClick()"> INIT Shortcut</button>-->
      <!--      <button (click)="stopChatShortcutClick()"> STOP Shortcut</button>-->

    </div>
  `,
})
export class AppComponent implements OnInit{
  public theme: 'blue' | 'grey' | 'red' = 'blue';
  public chatbotCoordinatorUrl: string = 'http://emersonu.xgubo.com:8080';
  public chatbotAvatarImageUrl: string = '';
  public userAvatarImageUrl: string = '';
  public sessionId: string;

  constructor(private apiService: ChatbotHttpApiService,
              ) {
  }

  ngOnInit() {
    console.log("Session Id in the ngInit: " + this.sessionId);
    console.log("Chatbot avatar image URL is: " + this.chatbotAvatarImageUrl);
    if (!this.sessionId) {
      launchChatbotWidget();
    }
  }

  @HostListener('window:launchChatbotSession', ['$event'])
  launchChatbotSession(eventsData: any) {
    this.sessionId = eventsData.detail.sessionId;
    initChatBotWidget(
        {
          sessionId: this.sessionId
        }
    );
  }

}
