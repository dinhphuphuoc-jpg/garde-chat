import { Component, OnInit } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import {AuthService} from "../service/auth.service";
import {UserDescriptor} from "../models/user-descriptor.model";

@Component({
  selector: 'app-signin',
  templateUrl: './signin.component.html',
  styleUrls: ['./signin.component.scss']
})
export class SigninComponent implements OnInit {
  username: string = '';
  password: string = '';
  isSignedin = false;

  error: string = '';

  constructor(private route: ActivatedRoute, private router: Router, private authService: AuthService) {
  }

  ngOnInit() {
    this.isSignedin = this.authService.isUserSignedin();

    if (this.isSignedin) {
      this.router.navigateByUrl('authorcanvas');
    }
  }

  clearMessages() {
    this.error = '';
  }

  doSignin() {
    this.clearMessages();
    if (this.username !== '' && this.username !== null && this.password !== '' && this.password !== null) {
      const request: UserDescriptor = {userName: this.username, userPwd: this.password, roles: [], enabled: true};
      let errorMessage: string = 'Either invalid credentials or something went wrong';

      try {
        this.authService.signin(request).subscribe((result: any) => {
          // this.router.navigateByUrl('home');
          this.router.navigateByUrl('authorcanvas');
        }, (err: any) => {
          this.error = errorMessage;
        });
      } catch (e) {
        this.error = errorMessage;
      }
    } else {
      this.error = 'Invalid Credentials';
    }
  }

}