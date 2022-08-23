import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthorCanvasComponent } from './author-canvas/author-canvas.component';
import { DemoComponent } from './demo/demo.component';
import {HomeComponent} from "./home/home.component";
import {SigninComponent} from "./signin/signin.component";
import {SignupComponent} from "./signup/signup.component";
import {ChangePasswordComponent} from "./change-password/change-password.component";
import {ManageUsersComponent} from "./manage-users/manage-users.component";

const routes: Routes = [
  {
    path: 'demo',
    component: DemoComponent
  },
  {
    path: 'authorcanvas',
    component: AuthorCanvasComponent
  },



  { path: '', redirectTo: '/authorcanvas', pathMatch: 'full' },
  { path: 'home', component: HomeComponent },
  { path: 'clientsignin', component: SigninComponent },
  { path: 'clientChangePassword', component: ChangePasswordComponent },
  { path: 'clientsignup', component: SignupComponent },
  { path: 'clientManageUsers', component: ManageUsersComponent },
];
@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
