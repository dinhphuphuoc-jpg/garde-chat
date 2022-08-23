import {NgModule} from '@angular/core';
import {BrowserModule} from '@angular/platform-browser';

import {AppRoutingModule} from './app-routing.module';
import {AppComponent} from './app.component';
import {DemoComponent} from './demo/demo.component';
import {AuthorCanvasComponent} from './author-canvas/author-canvas.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AngularMaterialModule} from './angular-material/angular-material.module';
import {HTTP_INTERCEPTORS, HttpClientModule} from "@angular/common/http";
import {DialogChatbotNameComponent} from './dialog-chatbot-name/dialog-chatbot-name.component';
import {FormsModule} from "@angular/forms";
import {MatDialogModule} from "@angular/material/dialog";
import {DialogEditChatnodeComponent} from './dialog-edit-chatnode/dialog-edit-chatnode.component';
import {DialogCreateDataSlotComponent} from './dialog-create-data-slot/dialog-create-data-slot.component';
import {DialogEditNodeTransitionComponent} from './dialog-edit-node-transition/dialog-edit-node-transition.component';
import {HomeComponent} from './home/home.component';
import {HttpInterceptorService} from "./service/http-interceptor.service";
import { SigninComponent } from './signin/signin.component';
import { SignupComponent } from './signup/signup.component';
import { ChangePasswordComponent } from './change-password/change-password.component';
import { ManageUsersComponent } from './manage-users/manage-users.component';
import {MatButtonModule} from "@angular/material/button";
import {MatSlideToggleModule} from "@angular/material/slide-toggle";
import {MatTooltipModule} from "@angular/material/tooltip";
import {DialogEditUserComponent} from "./dialog-edit-user/dialog-edit-user.component";

@NgModule({
  declarations: [
    AppComponent,
    DemoComponent,
    AuthorCanvasComponent,
    DialogChatbotNameComponent,
    DialogEditChatnodeComponent,
    DialogCreateDataSlotComponent,
    DialogEditNodeTransitionComponent,
    HomeComponent,
    SigninComponent,
    SignupComponent,
    ChangePasswordComponent,
    ManageUsersComponent,
    DialogEditUserComponent,
  ],
    imports: [
        BrowserModule,
        AppRoutingModule,
        AngularMaterialModule,
        BrowserAnimationsModule,
        FormsModule,
        HttpClientModule,
        MatDialogModule,
        MatButtonModule,
        MatSlideToggleModule,
        MatButtonModule,
        MatButtonModule,
        MatTooltipModule,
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
export class AppModule { }
