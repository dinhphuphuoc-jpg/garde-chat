import {NgModule} from '@angular/core';
import {BrowserModule} from '@angular/platform-browser';

import {AppRoutingModule} from './app-routing.module';
import {AppComponent} from './app.component';
import {AuthorCanvasComponent} from './author-canvas/author-canvas.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AngularMaterialModule} from './angular-material/angular-material.module';
import {HTTP_INTERCEPTORS, HttpClientModule} from "@angular/common/http";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import {MatDialogModule} from "@angular/material/dialog";
import {DialogEditChatnodeComponent} from './dialog-edit-chatnode/dialog-edit-chatnode.component';
import {DialogCreateDataSlotComponent} from './dialog-create-data-slot/dialog-create-data-slot.component';
import {DialogEditNodeTransitionComponent} from './dialog-edit-node-transition/dialog-edit-node-transition.component';
import {HomeComponent} from './home/home.component';
import {HttpInterceptorService} from "./service/http-interceptor.service";
import {SigninComponent} from './signin/signin.component';
import {SignupComponent} from './signup/signup.component';
import {ChangePasswordComponent} from './change-password/change-password.component';
import {ManageUsersComponent} from './manage-users/manage-users.component';
import {MatButtonModule} from "@angular/material/button";
import {MatSlideToggleModule} from "@angular/material/slide-toggle";
import {MatTooltipModule} from "@angular/material/tooltip";
import {DialogEditUserComponent} from "./dialog-edit-user/dialog-edit-user.component";
import {ManageBotsComponent} from './manage-bots/manage-bots.component';
import {DialogEditBotComponent} from './dialog-edit-bot/dialog-edit-bot.component';
import {AboutComponent} from './about/about.component';
import {ElementModule} from "./element.module";
import {DialogChatbotPropertiesComponent} from "./dialog-chatbot-properties/dialog-chatbot-properties.component";
import {MatSliderModule} from "@angular/material/slider";
import {MarkdownModule} from "ngx-markdown";
import {DragDropModule} from "@angular/cdk/drag-drop";
import {DialogEditUserBotCustodianship} from "./dialog-edit-user-bot-custodianship/dialog-edit-user-bot-custodianship";
import {ChatbotSessionDataReportsComponent} from "./manage-chatbot-reports/chatbot-session-data-reports.component";
import {MatSortModule} from "@angular/material/sort";
import {MatTableModule} from "@angular/material/table";
import {MatPaginatorModule} from "@angular/material/paginator";
import {ChatbotMediaLibraryComponent} from "./chatbot-media-library/chatbot-media-library.component";
import {DialogChatbotMediaItemComponent} from "./dialog-chatbot-media-item/dialog-chatbot-media-item.component";
import {DialogChatbotLlmComponent} from "./dialog-chatbot-llm/dialog-chatbot-llm.component";
import {ChatbotLlmLibraryComponent} from "./chatbot-llm-library/chatbot-llm-library.component";
import {ChatbotKnowledgeLibraryComponent} from "./chatbot-knowledge-library/chatbot-knowledge-library.component";
import {DialogChatbotKnowledgeComponent} from "./dialog-chatbot-knowledge/dialog-chatbot-knowledge.component";
import {ChatbotAiAssistantComponent} from "./chatbot-ai-assistant/chatbot-ai-assistant.component";
import {DialogChatbotAiAssistantComponent} from "./dialog-chatbot-ai-assistant/dialog-chatbot-ai-assistant.component";


@NgModule({
    declarations: [
        AppComponent,
        AuthorCanvasComponent,
        DialogEditChatnodeComponent,
        DialogCreateDataSlotComponent,
        DialogEditNodeTransitionComponent,
        HomeComponent,
        SigninComponent,
        SignupComponent,
        ChangePasswordComponent,
        ManageUsersComponent,
        DialogEditUserComponent,
        ManageBotsComponent,
        ChatbotSessionDataReportsComponent,
        DialogEditBotComponent,
        AboutComponent,
        DialogChatbotPropertiesComponent,
        DialogEditUserBotCustodianship,
        DialogChatbotMediaItemComponent,
        DialogChatbotLlmComponent,
        DialogChatbotKnowledgeComponent,
        DialogChatbotAiAssistantComponent,
        ChatbotMediaLibraryComponent,
        ChatbotLlmLibraryComponent,
        ChatbotKnowledgeLibraryComponent,
        ChatbotAiAssistantComponent,
    ],

    imports: [
        BrowserModule,
        AppRoutingModule,
        AngularMaterialModule,
        BrowserAnimationsModule,
        FormsModule,
        ElementModule,
        HttpClientModule,
        MatDialogModule,
        MatSlideToggleModule,
        MatButtonModule,
        MatTooltipModule,
        MatSliderModule,
        MatTableModule,
        MatSortModule,
        MatPaginatorModule,
        DragDropModule,
        MarkdownModule.forRoot(),
        ReactiveFormsModule,
    ],
    providers: [
        // AuthService,
        {
            provide: HTTP_INTERCEPTORS,
            useClass: HttpInterceptorService,
            multi: true
        }
    ],
    bootstrap: [AppComponent]
})
export class AppModule {
}
