import { Component, OnInit } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import {AuthService, Request} from "../service/auth.service";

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
      this.router.navigateByUrl('home');
    }
  }

  doSignin() {
    if (this.username !== '' && this.username !== null && this.password !== '' && this.password !== null) {
      const request: Request = {userName: this.username, userPwd: this.password};

      try {
        this.authService.signin(request).subscribe((result: any) => {
          //this.router.navigate(['/home']);
          this.router.navigateByUrl('home');
        });
      } catch (e) {
        this.error = 'Either invalid credentials or something went wrong';
      }
    } else {
      this.error = 'Invalid Credentials';
    }
  }

}