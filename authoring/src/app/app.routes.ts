import {Routes} from '@angular/router';
import {Signin} from './signin/signin';
import {Signup} from './signup/signup';
import {Home} from './home/home';
import {About} from './about/about';
import {Readme} from './readme/readme';
import {ChangePassword} from './change-password/change-password';
import {ManageBots} from './manage-bots/manage-bots';
import {ManageUsers} from './manage-users/manage-users';
import {ManageOllama} from './manage-ollama/manage-ollama';
import {ChatbotSessions} from './chatbot-sessions/chatbot-sessions';
import {AuthorCanvas} from './author-canvas/author-canvas';
import {LeaveGuard} from './author-canvas/can-leave-canvas';
import {ChatbotMediaLibrary} from './chatbot-media-library/chatbot-media-library';
import {ChatbotAiAssistantComponent} from './chatbot-ai-assistant/chatbot-ai-assistant-component';
import {ChatbotKnowledgeLibrary} from './chatbot-knowledge-library/chatbot-knowledge-library';
import {ManageLLMModelConfig} from './manage-llm-model-config/manage-llm-model-config';
import {ChatbotLocalLlmConfig} from './chatbot-local-llm-config/chatbot-local-llm-config';


export const routes: Routes = [
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: 'clientsignin', component: Signin},
  { path: 'clientsignup', component: Signup},
  { path: 'clientChangePassword', component: ChangePassword },
  { path: 'clientManageBots', component:  ManageBots},
  { path: 'clientManageUsers', component: ManageUsers },
  { path: 'clientManageLlmModels', component: ManageOllama },
  { path: 'clientManageLlmModelConfig', component: ManageLLMModelConfig },
  { path: 'clientManageBots/:chatbotId/sessions', component: ChatbotSessions },
  { path: 'authorcanvas/:chatbotId', component: AuthorCanvas, canDeactivate: [LeaveGuard] },
  { path: 'authorcanvas/:chatbotId/media-library', component: ChatbotMediaLibrary },
  { path: 'authorcanvas/:chatbotId/local-llm-config', component: ChatbotLocalLlmConfig },
  { path: 'authorcanvas/:chatbotId/ai-assistant', component: ChatbotAiAssistantComponent },
  { path: 'authorcanvas/:chatbotId/knowledge-library', component: ChatbotKnowledgeLibrary },

  { path: 'home', component: Home },
  { path: 'clientAbout', component: About },
  { path: 'readme', component: Readme },
];
