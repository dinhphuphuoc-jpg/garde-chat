import { Component, OnInit } from '@angular/core';
import { catchError } from 'rxjs/operators';
import {AuthService, Request} from "../service/auth.service";

@Component({
  selector: 'app-signup',
  templateUrl: './signup.component.html',
  styleUrls: ['./signup.component.scss']
})
export class SignupComponent implements OnInit {

  constructor(private authService: AuthService) { }

  username: string = '';
  password: string = '';

  user_roles: any = [
    {name:'User', value:'ROLE_USER', selected: false},
    {name:'Admin', value:'ROLE_ADMIN', selected: false},
    {name:'Anonymous', value:'ROLE_ANONYMOUS', selected: false},
  ]

  selectedRoles: string[] = [];

  error: string = '';
  success: string = '';

  ngOnInit(): void {
  }

  onChangeCategory(event: any, role: any) {
    this.selectedRoles.push(role.value);
  }

  doSignup() {
    if(this.username !== '' && this.username !== null && this.password !== '' && this.password !== null && this.selectedRoles.length > 0) {
      const request: Request = { userName: this.username, userPwd: this.password, roles: this.selectedRoles};

      try {
        this.authService.signup(request).subscribe((result: any) => {
          //console.log(result);
          //this.success = 'Signup successful';
          this.success = result;
        });
      } catch (e) {
        //console.log(err);
        this.error = 'Something went wrong during signup';
      }
    } else {
      this.error = 'All fields are mandatory';
    }
  }

}