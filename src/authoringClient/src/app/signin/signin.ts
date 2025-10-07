import { Component } from '@angular/core';
import {FormsModule} from '@angular/forms';
import {MatProgressSpinnerModule} from '@angular/material/progress-spinner';
import {NgIf} from '@angular/common';
import {ActivatedRoute, Router, RouterLinkWithHref} from '@angular/router';
import {AuthService} from '../service/auth-service';
import {UserDescriptor} from '../models/user-descriptor.model';

@Component({
  selector: 'app-signin',
  imports: [
    FormsModule,
    MatProgressSpinnerModule,
    RouterLinkWithHref
  ],
  templateUrl: './signin.html',
  styleUrl: './signin.scss'
})
export class Signin {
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
