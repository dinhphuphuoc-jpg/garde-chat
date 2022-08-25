import { Component, OnInit } from '@angular/core';
import {AuthService} from "../service/auth.service";
import {UserDescriptor} from "../models/user-descriptor.model";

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
  ]

  selectedRoles: string[] = [];
  rolesMap: Set<string> = new Set<string>();

  error: string = '';
  success: string = '';

  ngOnInit(): void {
  }

  onChangeCategory(event: any, role: any) {
    if (event.target.checked) {
      this.rolesMap.add(role.value);
    } else {
      this.rolesMap.delete(role.value);
    }
    this.selectedRoles = [];
    this.rolesMap.forEach(s => this.selectedRoles.push(s));
  }

  clearMessages() {
    this.error = '';
    this.success = '';
  }

  doSignup() {
    this.clearMessages();
    if(this.username !== '' && this.username !== null && this.password !== '' && this.password !== null && this.selectedRoles.length > 0) {
      const request: UserDescriptor = { userName: this.username, userPwd: this.password, roles: this.selectedRoles, enabled: true};

      try {
        this.authService.signup(request).subscribe(
            (result: any) => {
              this.success = result;
            },
            (err:any) => {
              this.error = err.error;
            }
          );
      } catch (e) {
        this.error = 'Something went wrong during signup';
      }

    } else {
      this.error = 'All fields are mandatory';
    }
  }
}