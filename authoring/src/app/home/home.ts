import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {HttpClient} from '@angular/common/http';
import {AuthService} from '../service/auth-service';
import {GreetingService} from '../service/greeting-service';

@Component({
  selector: 'app-home',
  imports: [
  ],
  templateUrl: './home.html',
  styleUrl: './home.scss'
})
export class Home implements OnInit{

  isSignedin = false;

  signedinUser: string = '';

  greeting: any[] = [];

  constructor(private route: ActivatedRoute, private router: Router, private http: HttpClient, private authService: AuthService, private greetingService: GreetingService) {
  }

  ngOnInit() {
    this.isSignedin = this.authService.isUserSignedin();
    this.signedinUser = this.authService.getSignedinUser();
  }

  doSignout() {
    this.authService.signout().subscribe(value => {
      this.router.navigateByUrl('clientsignin');
    });
  }


}
