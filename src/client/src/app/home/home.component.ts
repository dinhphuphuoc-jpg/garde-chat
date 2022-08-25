import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import {AuthService} from "../service/auth.service";
import {GreetingService} from "../service/greeting.service";

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent implements OnInit {

  isSignedin = false;

  signedinUser: string = '';

  greeting: any[] = [];

  constructor(private route: ActivatedRoute, private router: Router, private http: HttpClient, private authService: AuthService, private greetingService: GreetingService) {
  }

  ngOnInit() {
    this.isSignedin = this.authService.isUserSignedin();
    this.signedinUser = this.authService.getSignedinUser();

    // if (!this.authService.isUserSignedin()) {
    //   this.router.navigateByUrl('clientsignin');
    // }
    //
    // if (this.isSignedin) {
    //   try {
    //     this.greetingService.getByUserRole().subscribe((result: string) => this.greeting.push(result));
    //   } catch (e) {
    //     console.log('/user - You are not authorized');
    //   }
    //
    //   try {
    //     this.greetingService.getByAdminRole().subscribe((result: string) => this.greeting.push(result));
    //   } catch (e) {
    //     console.log('/admin - You are not authorized');
    //   }
    //
    //   try {
    //     this.greetingService.getByUserOrAdminRole().subscribe((result: string) => this.greeting.push(result));
    //   } catch (e) {
    //     console.log('/userOrAdmin - You are not authorized');
    //   }
    //
    //   try {
    //     this.greetingService.getByAnonymousRole().subscribe((result: string) => this.greeting.push(result));
    //   } catch (e) {
    //     console.log('/anonymous - You are not authorized');
    //   }
    //
    // }
  }

  doSignout() {
    this.authService.signout();
  }

}