import {AfterViewInit, Component, OnInit} from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import {AuthService} from "./service/auth.service";


@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnInit, AfterViewInit {
  isChatapp: boolean = true;
  constructor(private route: ActivatedRoute, public router: Router, private authService: AuthService) {
  }

  ngOnInit(): void {
    console.log(location);
    if (location.pathname.indexOf("/chatapp") === -1)
      this.isChatapp = false;
    this.signInCheck();

  }

  ngAfterViewInit() {
  }

  getUsername(): string {
    return this.authService.getSignedinUser()
  }

  signInCheck() {
    if (this.isChatapp)
      return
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
    if (this.isChatapp ||
        this.router.url.startsWith('/authorcanvas') ||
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
    this.router.navigateByUrl('clientManageBots');
    return;
  }
}
