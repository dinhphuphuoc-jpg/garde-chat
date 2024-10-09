import { NgModule } from '@angular/core'
import { CommonModule } from '@angular/common'
import { ChatAvatarComponent } from './chat-avatar/chat-avatar.component'
import { ChatWidgetComponent } from './chat-widget/chat-widget.component'
import { ChatInputComponent } from './chat-input/chat-input.component'
import { ChatConfigComponent } from './chat-config/chat-config.component';
import { BotTypingComponent } from './bot-typing/bot-typing.component'
import {HttpClientModule} from "@angular/common/http";
import {MatIconModule} from "@angular/material/icon";
import {MatTooltipModule} from "@angular/material/tooltip";
import {RouterModule} from "@angular/router";
import {ChatYoutubePlayerComponent} from "./chat-youtube-player/chat-youtube-player.component";
import {MatButtonModule} from "@angular/material/button";
import {MarkdownModule} from "ngx-markdown";
import {MatTableModule} from "@angular/material/table";
import {MatPaginatorModule} from "@angular/material/paginator";
import {MatSortModule} from "@angular/material/sort";
import {FormsModule} from "@angular/forms";


@NgModule({
    imports: [CommonModule, HttpClientModule, MatIconModule, MatButtonModule, MatIconModule, MatTooltipModule, MarkdownModule.forRoot(), MatSortModule,
        MatTableModule,MatPaginatorModule, FormsModule],
    declarations: [ChatAvatarComponent, ChatWidgetComponent, ChatInputComponent, ChatConfigComponent, BotTypingComponent, ChatYoutubePlayerComponent],
    exports: [ChatWidgetComponent, ChatConfigComponent],
    providers: [{ provide: Window, useValue: window }]
})
export class ChatModule {}
