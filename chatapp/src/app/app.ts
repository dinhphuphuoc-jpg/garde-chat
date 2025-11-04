import { Component } from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {DomSanitizer} from '@angular/platform-browser';
import {MatIconModule, MatIconRegistry} from '@angular/material/icon';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    MatIconModule,
    RouterOutlet
  ],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  isEmbedded = false;
  showChat = false;
  params: Record<string, string> = {};

  constructor(private matIconRegistry: MatIconRegistry,
              private domSanitizer: DomSanitizer) {
    this.matIconRegistry.addSvgIcon("playCircleLogo", this.domSanitizer.bypassSecurityTrustResourceUrl("assets/play-circle.svg"));
  }

  ngOnInit() {
    // Detect if embedded (i.e. loaded in an iframe or injected via script)
    this.isEmbedded = window.self !== window.top;

    // Listen for a postMessage if needed later (e.g. open chat from host page)
    window.addEventListener('message', (event) => {
      if (event.data === 'openChat') {
        this.toggleChat();
      }
    });
  }

  toggleChat() {
    this.showChat = !this.showChat;
  }
}
