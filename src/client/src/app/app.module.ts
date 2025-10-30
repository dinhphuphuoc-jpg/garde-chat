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
import {MatSortModule} from "@angular/material/sort";
import {MatTableModule} from "@angular/material/table";
import {MatPaginatorModule} from "@angular/material/paginator";
import {ChatbotMediaLibraryComponent} from "./chatbot-media-library/chatbot-media-library.component";
import {DialogChatbotMediaItemComponent} from "./dialog-chatbot-media-item/dialog-chatbot-media-item.component";
import {ChatbotKnowledgeLibraryComponent} from "./chatbot-knowledge-library/chatbot-knowledge-library.component";
import {DialogChatbotKnowledgeComponent} from "./dialog-chatbot-knowledge/dialog-chatbot-knowledge.component";
import {ChatbotAiAssistantComponent} from "./chatbot-ai-assistant/chatbot-ai-assistant.component";
import {DialogChatbotAiAssistantComponent} from "./dialog-chatbot-ai-assistant/dialog-chatbot-ai-assistant.component";
import {DialogImportExportChatbotComponent} from "./dialog-import-export-chatbot/dialog-import-export-chatbot.component";
import {ReadmeComponent} from "./readme/readme.component";
import {ChatbotSessionsComponent} from "./chatbot-sessions/chatbot-sessions.component";
import {DialogNewSessionComponent} from "./dialog-new-session/dialog-new-session.component";
import {MatNativeDateModule} from "@angular/material/core";
import {DialogViewDataSlotsComponent} from "./dialog-view-dataslots/dialog-view-data-slots.component";
import {DialogViewTranscriptComponent} from "./dialog-view-transcript/dialog-view-transcript.component";
import {DialogErrorMessageComponent} from "./dialog-error-message/dialog-error-message.component";
import {ClipboardModule} from "@angular/cdk/clipboard";
import {DialogEditUtteranceComponent} from "./dialog-edit-utterance/dialog-edit-utterance.component";
import {ManageLlmModelsComponent} from "./manage-llm-models/manage-llm-models.component";
import {JsonEditorComponent} from "./json-editor/json-editor.component";
import {
    DialogViewCustodiansChatbotComponent
} from "./dialog-view-custodians-chatbot/dialog-view-custodians-chatbot.component";
import {
    DialogChatbotValidationErrorsComponent
} from "./dialog-chabot-validation-errors/dialog-chatbot-validation-errors.component";
import {
    DialogChatbotAiAssistantChatHxComponent
} from "./dialog-chatbot-ai-assistant-chat-hx/dialog-chatbot-ai-assistant-chat-hx.component";
import {MatChipRow} from "@angular/material/chips";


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
        ManageLlmModelsComponent,
        DialogEditUserComponent,
        ManageBotsComponent,
        DialogEditBotComponent,
        AboutComponent,
        DialogChatbotPropertiesComponent,
        DialogEditUserBotCustodianship,
        DialogErrorMessageComponent,
        DialogChatbotMediaItemComponent,
        DialogChatbotValidationErrorsComponent,
        DialogChatbotKnowledgeComponent,
        DialogChatbotAiAssistantComponent,
        DialogChatbotAiAssistantChatHxComponent,
        DialogImportExportChatbotComponent,
        DialogEditUtteranceComponent,
        DialogNewSessionComponent,
        DialogViewCustodiansChatbotComponent,
        DialogViewDataSlotsComponent,
        DialogViewTranscriptComponent,
        ChatbotMediaLibraryComponent,
        ChatbotKnowledgeLibraryComponent,
        ChatbotAiAssistantComponent,
        ReadmeComponent,
        ChatbotSessionsComponent,
        JsonEditorComponent,

    ],

    imports: [
        BrowserModule,
        AppRoutingModule,
        AngularMaterialModule,
        BrowserAnimationsModule,
        ClipboardModule,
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
        MatNativeDateModule,
        DragDropModule,
        MarkdownModule.forRoot(),
        ReactiveFormsModule,
        MatChipRow,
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
