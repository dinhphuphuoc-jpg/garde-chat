import { Component, ElementRef, EventEmitter, Input, OnInit, Output, ViewChild, ViewEncapsulation } from '@angular/core'

@Component({
  selector: 'chat-input',
  template: `
    <textarea [disabled]="disabled" type="text" class="chat-input-text" placeholder="{{getPlaceHolder()}}"
              #message (keydown.enter)="onSubmit()" [(ngModel)]="typedMessage" (keyup.enter)="typedMessage = ''" (keyup.escape)="dismiss.emit()"></textarea>
    <button [disabled]="disabled" type="submit" class="chat-input-submit" (click)="onSubmit()">
      {{buttonText}}
    </button>
  `,
  encapsulation: ViewEncapsulation.None,
  styleUrls: ['./chat-input.component.css'],
})
export class ChatInputComponent implements OnInit {
  @Input() public buttonText = '↩︎'
  @Input() public language: string = '';
  @Input() public disabled: boolean = false;
  @Input() public operatorOnline: boolean = true;
  @Input() public botTyping: boolean = false;
  @Input() public focus = new EventEmitter();
  @Output() public send = new EventEmitter();
  @Output() public dismiss = new EventEmitter();
  @ViewChild('message', { static: true }) message?: ElementRef;
  public typedMessage: string = "";

  ngOnInit() {
    this.focus.subscribe(() => this.focusMessage())
  }

  public focusMessage() {
    this.message?.nativeElement.focus()
  }

  public getMessage() {
    return this.message?.nativeElement.value
  }

  public getPlaceHolder(): string {
    if (!this.operatorOnline) {
      return this.getChatSessionTerminatedMessage();
    }
    if (this.botTyping) {
      return this.getBotTypingMessage();
    }
    if (this.disabled) {
      return this.getSelectOneOfTheOptionsMessage();
    }
    return this.getTypeMessageMessage();
  }

  getBotTypingMessage(): string {
    let message: string = "Wait, bot is typing...";
    switch (this.language) {
      case 'es':
        message = 'Chatbot está escribiendo...';
        break;
      default:
        break;
    }
    return message;
  }

  getChatSessionTerminatedMessage(): string {
    let message: string = "Chat session terminated.";
    switch (this.language) {
      case 'es':
        message = "Sesión de chat finalizada.";
        break;
      default:
        break;
    }
    return message;
  }

  getSelectOneOfTheOptionsMessage(): string {
    let message: string = "Select one of the options";
    switch (this.language) {
      case 'es':
        message = "Elige una opción";
        break;
      default:
        break;
    }
    return message;
  }

  getTypeMessageMessage(): string {
    let message: string = "Type message...";
    switch (this.language) {
      case 'es':
        message = "Escriba el mensaje...";
        break;
      default:
        break;
    }
    return message;
  }



  public clearMessage() {
    this.typedMessage = '';
    // if (this.message)
    //   this.message.nativeElement.value = '';
  }

  onSubmit() {
    let message: string = "";
    if (this.typedMessage.trim() === '') {
      return
    }
    //TODO: THIS IS A TEMP SOLUTION SO WE CAN ALLOW USERS TO TYPE DOUBLE QUOTES WITHOUT BREAKING THE CONTENT
    message = this.typedMessage.replace("\"", "'");
    this.send.emit({ message })
    this.clearMessage()
    this.focusMessage()
  }

}
