import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthorCanvasComponent } from './author-canvas/author-canvas.component';
import {HomeComponent} from "./home/home.component";
import {SigninComponent} from "./signin/signin.component";
import {SignupComponent} from "./signup/signup.component";
import {ChangePasswordComponent} from "./change-password/change-password.component";
import {ManageUsersComponent} from "./manage-users/manage-users.component";
import {ManageBotsComponent} from "./manage-bots/manage-bots.component";
import {AboutComponent} from "./about/about.component";
import {ChatWidgetComponent} from "./widget-element";
import {ChatbotMediaLibraryComponent} from "./chatbot-media-library/chatbot-media-library.component";

import {ChatbotKnowledgeLibraryComponent} from "./chatbot-knowledge-library/chatbot-knowledge-library.component";
import {ChatbotAiAssistantComponent} from "./chatbot-ai-assistant/chatbot-ai-assistant.component";
import {ReadmeComponent} from "./readme/readme.component";
import {ChatbotSessionsComponent} from "./chatbot-sessions/chatbot-sessions.component";
import {LeaveGuard} from "./author-canvas/can-leave-canvas";
import {ManageLlmModelsComponent} from "./manage-llm-models/manage-llm-models.component";
import {ChatbotDashboardComponent} from "./chatbot-dashboard/chatbot-dashboard.component";

const routes: Routes = [
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: 'home', component: HomeComponent },
  { path: 'clientsignin', component: SigninComponent },
  { path: 'readme', component: ReadmeComponent },
  { path: 'clientChangePassword', component: ChangePasswordComponent },
  { path: 'clientsignup', component: SignupComponent },
  { path: 'clientManageUsers', component: ManageUsersComponent },
  { path: 'clientManageLlmModels', component: ManageLlmModelsComponent },
  { path: 'clientManageBots', component: ManageBotsComponent },
  { path: 'clientManageBots/:chatbotId/sessions', component: ChatbotSessionsComponent },
  { path: 'clientDashboard', component: ChatbotDashboardComponent },
  { path: 'clientAbout', component: AboutComponent },
  { path: 'authorcanvas/:chatbotId', component: AuthorCanvasComponent, canDeactivate: [LeaveGuard] },
  { path: 'authorcanvas/:chatbotId/media-library', component: ChatbotMediaLibraryComponent },

  { path: 'authorcanvas/:chatbotId/knowledge-library', component: ChatbotKnowledgeLibraryComponent },
  { path: 'authorcanvas/:chatbotId/ai-assistant', component: ChatbotAiAssistantComponent },
  { path: 'chatapp/:sessionId', component: ChatWidgetComponent },
  { path: 'chatapp/:sessionId/profile/:launchProfile', component: ChatWidgetComponent },
];
@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
  providers: [LeaveGuard]
})
export class AppRoutingModule { }
