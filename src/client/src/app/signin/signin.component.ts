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
  signingIn: boolean = false;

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
    this.signingIn = true;
    this.clearMessages();
    if (this.username !== '' && this.username !== null && this.password !== '' && this.password !== null) {
      const request: UserDescriptor = {userName: this.username, userPwd: this.password, roles: [], enabled: true};

      this.authService.signin(request).subscribe({
        next: (value: any) => {
          this.signingIn = false;
          this.router.navigateByUrl('home');
        },
        error: (err: any) => {
          this.signingIn = false;
          this.error = 'Invalid Credentials';
        },
        complete: () => {

        },
      });

    }
  }
}