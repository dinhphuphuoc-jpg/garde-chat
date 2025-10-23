import { Routes } from '@angular/router';
import {ChatWidget} from './chat-widget/chat-widget';
import {Home} from './home/home';

export const routes: Routes = [
  // ... your existing routes
  { path: '', component: Home }, // This wildcard route matches any path not matched by other routes
  { path: ':sessionId', component: ChatWidget }, // This wildcard route matches any path not matched by other routes
  { path: '**', redirectTo: '' } // Wildcard route - redirects unmatched paths to home
];
