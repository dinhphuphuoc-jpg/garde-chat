import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthorCanvasComponent } from './author-canvas/author-canvas.component';
import { DemoComponent } from './demo/demo.component';
import {HomeComponent} from "./home/home.component";
import {SigninComponent} from "./signin/signin.component";
import {SignupComponent} from "./signup/signup.component";

const routes: Routes = [
  {
    path: 'demo',
    component: DemoComponent
  },
  {
    path: 'authorcanvas',
    component: AuthorCanvasComponent
  },



  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: 'home', component: HomeComponent },
  { path: 'clientsignin', component: SigninComponent },
  { path: 'clientsignup', component: SignupComponent },
];
@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
