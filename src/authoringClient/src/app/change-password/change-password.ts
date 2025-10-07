import {Component, OnInit} from '@angular/core';
import {FormsModule} from "@angular/forms";
import {NgIf} from "@angular/common";
import {RouterLinkWithHref} from "@angular/router";
import {SharedMaterialModule} from '../shared-material.module';
import {AuthService} from '../service/auth-service';

@Component({
  selector: 'app-change-password',
    imports: [
        FormsModule,
      SharedMaterialModule,
        RouterLinkWithHref
    ],
  templateUrl: './change-password.html',
  styleUrl: './change-password.scss'
})
export class ChangePassword implements OnInit {

  constructor(private authService: AuthService) { }

  password1: string = '';
  password2: string = '';
  minimumLength: number = 8;

  error: string = '';
  success: string = '';

  ngOnInit(): void {
  }

  clearMessages() {
    this.error = '';
    this.success = '';
  }

  doChangePassword() {
    this.clearMessages();

    //this code is here in case we want to run a code to clean passwords or validate using regular expression.
    let cleanPassword1: string = this.password1;//.trim();
    let cleanPassword2: string = this.password2;//.trim();

    if (cleanPassword1.length < 8) {
      this.error = 'Password must have a minimum of ' + this.minimumLength + ' characters';
      return;
    }

    if (cleanPassword1 !== cleanPassword2) {
      this.error = "Passwords don't match";
      return;
    }

    try {
      this.authService.changePassword(cleanPassword1).subscribe(
        (result: any) => {
          this.success = result;
        },
        (err:any) => {
          this.error = err.error;
        }
      );
    } catch (e) {
      this.error = 'Something went wrong during password change';
    }
  }

}
