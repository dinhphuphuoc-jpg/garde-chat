import {RouterModule, Routes} from '@angular/router';
import {Signin} from './signin/signin';
import {Signup} from './signup/signup';
import {Home} from './home/home';
import {About} from './about/about';
import {Readme} from './readme/readme';
import {ChangePassword} from './change-password/change-password';
import {ManageBots} from './manage-bots/manage-bots';
import {ManageUsers} from './manage-users/manage-users';
import {ManageLlmModels} from './manage-llm-models/manage-llm-models';
import {ChatbotSessions} from './chatbot-sessions/chatbot-sessions';
import {AuthorCanvas} from './author-canvas/author-canvas';
import {LeaveGuard} from './author-canvas/can-leave-canvas';
import {ChatbotMediaLibrary} from './chatbot-media-library/chatbot-media-library';
import {NgModule} from '@angular/core';
import {ChatbotAiAssistantComponent} from './chatbot-ai-assistant/chatbot-ai-assistant-component';
import {ChatbotKnowledgeLibrary} from './chatbot-knowledge-library/chatbot-knowledge-library';
import {ChatbotTranslation} from './chatbot-translation/chatbot-translation';

export const routes: Routes = [
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: 'clientsignin', component: Signin},
  { path: 'clientsignup', component: Signup},
  { path: 'clientChangePassword', component: ChangePassword },
  { path: 'clientManageBots', component:  ManageBots},
  { path: 'clientManageUsers', component: ManageUsers },
  { path: 'clientManageLlmModels', component: ManageLlmModels },
  { path: 'clientManageBots/:chatbotId/sessions', component: ChatbotSessions },
  { path: 'authorcanvas/:chatbotId', component: AuthorCanvas, canDeactivate: [LeaveGuard] },
  { path: 'authorcanvas/:chatbotId/media-library', component: ChatbotMediaLibrary },
  { path: 'authorcanvas/:chatbotId/ai-assistant', component: ChatbotAiAssistantComponent },
  { path: 'authorcanvas/:chatbotId/knowledge-library', component: ChatbotKnowledgeLibrary },
  { path: 'authorcanvas/:chatbotId/chatbot-translation', component: ChatbotTranslation },

  { path: 'home', component: Home },
  { path: 'clientAbout', component: About },
  { path: 'readme', component: Readme },
];
// @NgModule({
//   imports: [RouterModule.forRoot(routes)],
//   exports: [RouterModule],
//   providers: [LeaveGuard]
// })
// export class AppRoutesModule { }




// const routes: Routes = [
//   { path: '', redirectTo: '/home', pathMatch: 'full' },
//   { path: 'home', component: HomeComponent },
//   { path: 'clientsignin', component: SigninComponent },
//   { path: 'readme', component: ReadmeComponent },
//   { path: 'clientChangePassword', component: ChangePasswordComponent },
//   { path: 'clientsignup', component: SignupComponent },
//   { path: 'clientManageUsers', component: ManageUsersComponent },
//   { path: 'clientManageLlmModels', component: ManageLlmModelsComponent },
//   { path: 'clientManageBots', component: ManageBotsComponent },
//   { path: 'clientManageBots/:chatbotId/sessions', component: ChatbotSessionsComponent },
//   { path: 'clientAbout', component: AboutComponent },
//   { path: 'authorcanvas/:chatbotId', component: AuthorCanvasComponent, canDeactivate: [LeaveGuard] },
//   { path: 'authorcanvas/:chatbotId/media-library', component: ChatbotMediaLibraryComponent },
//
//   { path: 'authorcanvas/:chatbotId/knowledge-library', component: ChatbotKnowledgeLibraryComponent },
//   { path: 'authorcanvas/:chatbotId/ai-assistant', component: ChatbotAiAssistantComponent },
//   { path: 'chatapp/:sessionId', component: ChatWidgetComponent },
//   { path: 'chatapp/:sessionId/profile/:launchProfile', component: ChatWidgetComponent },
// ];
// @NgModule({
//   imports: [RouterModule.forRoot(routes)],
//   exports: [RouterModule],
//   providers: [LeaveGuard]
// })
