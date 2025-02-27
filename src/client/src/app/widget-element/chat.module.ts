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
import {MatButtonModule} from "@angular/material/button";
import {MarkdownModule} from "ngx-markdown";
import {MatTableModule} from "@angular/material/table";
import {MatPaginatorModule} from "@angular/material/paginator";
import {MatSortModule} from "@angular/material/sort";
import {FormsModule} from "@angular/forms";
import {YoutubeDialogComponent} from "./youtube-dialog/youtube-dialog.component";
import {ChatViewMediaComponent} from "./chat-view-media/chat-view-media.component";


@NgModule({
    imports: [CommonModule, HttpClientModule, MatIconModule, MatButtonModule, MatIconModule, MatTooltipModule, MarkdownModule.forRoot(), MatSortModule,
        MatTableModule,MatPaginatorModule, FormsModule],
    declarations: [ChatAvatarComponent, ChatWidgetComponent, ChatViewMediaComponent, ChatInputComponent, ChatConfigComponent, BotTypingComponent, YoutubeDialogComponent],
    exports: [ChatWidgetComponent, ChatViewMediaComponent, ChatConfigComponent, YoutubeDialogComponent],
    providers: [{ provide: Window, useValue: window }]
})
export class ChatModule {}
