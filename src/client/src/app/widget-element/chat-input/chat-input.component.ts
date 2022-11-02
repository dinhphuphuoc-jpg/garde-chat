import { Component, ElementRef, EventEmitter, Input, OnInit, Output, ViewChild, ViewEncapsulation } from '@angular/core'

@Component({
  selector: 'chat-input',
  template: `
    <textarea [disabled]="disabled" type="text" class="chat-input-text" placeholder="{{getPlaceHolder()}}"
              #message (keydown.enter)="onSubmit()" (keyup.enter)="message.value = ''" (keyup.escape)="dismiss.emit()"></textarea>
    <button [disabled]="disabled" type="submit" class="chat-input-submit" (click)="onSubmit()">
      {{buttonText}}
    </button>
  `,
  encapsulation: ViewEncapsulation.None,
  styleUrls: ['./chat-input.component.css'],
})
export class ChatInputComponent implements OnInit {
  @Input() public buttonText = '↩︎'
  @Input() public disabled: boolean = false;
  @Input() public operatorOnline: boolean = true;
  @Input() public botTyping: boolean = false;
  @Input() public focus = new EventEmitter()
  @Output() public send = new EventEmitter()
  @Output() public dismiss = new EventEmitter()
  @ViewChild('message', { static: true }) message?: ElementRef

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
      return "Chat session terminated.";
    }
    if (this.botTyping) {
      return "Wait, bot is typing...";
    }
    if (this.disabled) {
      return "Select one of the options";
    }
    return "Type message..."
  }

  public clearMessage() {
    if (this.message)
      this.message.nativeElement.value = ''
  }

  onSubmit() {
    const message = this.getMessage()
    if (message.trim() === '') {
      return
    }
    this.send.emit({ message })
    this.clearMessage()
    this.focusMessage()
  }

}
