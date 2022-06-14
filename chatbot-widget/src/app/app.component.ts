import { Component } from '@angular/core'

@Component({
  selector: 'app-root',
  template: `
    <chat-config [(theme)]="theme"></chat-config>
    <chat-widget [theme]="theme" [serverUrl]="serverUrl" [senderId]="sender" ></chat-widget>
  `,
})
export class AppComponent {
  public theme: 'blue' | 'grey' | 'red' = 'blue';
  public serverUrl: string = 'http://localhost:5005/webhooks/rest/webhook';
  public sender: string= 'demo';
}
