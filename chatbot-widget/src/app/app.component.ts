import { Component } from '@angular/core'
import {ChatbotHttpApiService} from "./services/chatbot-http-api.service";

@Component({
  selector: 'app-root',
  template: `
    <chat-config [(theme)]="theme"></chat-config>
    <chat-widget *ngIf="rasaServerUrl" [theme]="theme" [chatServerUrl]="rasaServerUrl" [sessionId]="sessionId" [initialIntent]="initialIntent" ></chat-widget>
    <div>
      <button *ngIf="!sessionId" (click)="registerButtonClick()">Register Demo session</button>
      <button *ngIf="sessionId && !rasaServerUrl" (click)="launchButtonClick()">Launch button</button>
      <button *ngIf="rasaServerUrl" (click)="restartButtonClick()">Restart</button>
    </div>
  `,
})
export class AppComponent {
  public theme: 'blue' | 'grey' | 'red' = 'blue';
  public launchServerUrl: string = 'http://localhost:8080/coordinator/launch/';
  public rasaServerUrl: string;
  public sessionId: string;
  public initialIntent: string= '';

  constructor(private apiService: ChatbotHttpApiService) {
  }

  restartButtonClick() {
    this.sessionId = null;
    this.rasaServerUrl = null;

  }

  registerButtonClick() {
    let registerUrl: string = 'http://localhost:8080/coordinator/registerSession';
    let data = {
      chatbotId: 17,
      sessionId: 'demo',
      initialData: {
        firstName: 'FirstnameOfPatient',
        lastName: 'LastnameOfPatient',
      },
      startBy: null,
      finishBy: null,
      initialIntent: 'start',
      callbackUrl: 'callbackIsHere'
    }
    this.apiService.register(registerUrl, data).subscribe( (result: string) => {
      this.sessionId = result;
    },
        error => {alert(error)});
  }

  launchButtonClick() {

    this.apiService.launch(this.launchServerUrl + this.sessionId).subscribe( (result: string) => {
      this.rasaServerUrl = result;
    });


  }

}
