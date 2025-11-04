import {Component, Input, OnInit} from '@angular/core';
import {DomSanitizer, SafeUrl} from "@angular/platform-browser";
import {SharedMaterialModule} from '../shared-material.module';

@Component({
  selector: 'chat-avatar',
  template: `
    <img class="avatar" [attr.src]="sanitized" [matTooltip]="displayName"/>
  `,
  imports: [SharedMaterialModule,],
  styles: [`
    .avatar {
      height: 30px;
      width: 30px;
      border-radius: 50%;
      float: left;
      margin-right: 10px;
    }
  `]
})
export class ChatAvatarComponent implements OnInit{
  @Input() public image?: string;
  @Input() public displayName: string ='';
  public sanitized?: SafeUrl;

  constructor(public domSanitizer: DomSanitizer) {
  }

  ngOnInit(): void {
    if (this.image)
      this.sanitized = this.domSanitizer.bypassSecurityTrustUrl(this.image);
  }
}

