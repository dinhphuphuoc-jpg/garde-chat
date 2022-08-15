import { Component } from '@angular/core';
import {Router} from "@angular/router";
import {HttpClient} from "@angular/common/http";

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent {
  title = 'authorbot';
  constructor(public router: Router,
              public http: HttpClient
  ) {
    let greeting = {};

    http.get('http://localhost:8080/resource').subscribe( (data: any)=> {
      greeting = data;
    } )
  }

}
