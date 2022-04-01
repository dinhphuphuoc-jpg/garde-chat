import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { DemoComponent } from './demo/demo.component';
import { AuthorCanvasComponent } from './author-canvas/author-canvas.component';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { AngularMaterialModule } from './angular-material/angular-material.module';
import {ChatbotService} from "./service/chatbot.service";
import {HttpClientModule} from "@angular/common/http";
import { DialogChatbotNameComponent } from './dialog-chatbot-name/dialog-chatbot-name.component';
import {FormsModule} from "@angular/forms";
import {MatDialogModule} from "@angular/material/dialog";
import { DialogEditChatnodeComponent } from './dialog-edit-chatnode/dialog-edit-chatnode.component';

@NgModule({
  declarations: [
    AppComponent,
    DemoComponent,
    AuthorCanvasComponent,
    DialogChatbotNameComponent,
    DialogEditChatnodeComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    AngularMaterialModule,
    BrowserAnimationsModule,
    FormsModule,
    HttpClientModule,
    MatDialogModule
  ],
  providers: [
      // ChatbotService
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
