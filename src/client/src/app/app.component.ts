import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import {AuthService} from "./service/auth.service";


@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnInit {
  constructor(private route: ActivatedRoute, public router: Router, private authService: AuthService) {
  }

  ngOnInit(): void {
    this.signInCheck();
  }

  getUsername(): string {
    return this.authService.getSignedinUser()
  }

  signInCheck() {
    // this.isSignedin = this.authService.isUserSignedin();
    let isSignedin: boolean = this.authService.isUserSignedin();

    if (!isSignedin) {
      this.router.navigateByUrl('clientsignin');
      return;
    }
  }

  goHome(){
    this.router.navigateByUrl('home');
  }

  showSideNav(): boolean {
    if (this.router.url ==='/authorcanvas' ||
        this.router.url === '/clientsignin' ||
        this.router.url === '/clientsignup' ||
        this.router.url === '/clientChangePassword'
    ) {
      return false;
    }
    return true;
  }


  showToolbar(): boolean {
    let hasUser:boolean = this.getUsername() ? true : false;
    return hasUser;
    // if (
    //     this.router.url === '/clientsignin' ||
    //     this.router.url === '/clientsignup' ||
    //     this.router.url === '/clientChangePassword'
    // ) {
    //   return false;
    // }
    // return true;
  }


  signoutClick() {
    this.authService.signout();
  }

  passwordChangeClick() {
    this.router.navigateByUrl('clientChangePassword');
    return;
  }
  manageUsersClick() {
    this.router.navigateByUrl('clientManageUsers');
    return;
  }
  botsClick() {
    this.router.navigateByUrl('authorcanvas');
    return;
  }
}
