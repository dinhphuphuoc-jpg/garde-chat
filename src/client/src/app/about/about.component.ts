import { Component, OnInit } from '@angular/core';
import {GreetingService} from "../service/greeting.service";

@Component({
  selector: 'app-about',
  templateUrl: './about.component.html',
  styleUrls: ['./about.component.scss']
})
export class AboutComponent implements OnInit {

  readme: string | undefined;

  constructor(private greetingService: GreetingService,
              ) {
  }

  ngOnInit(): void {
    this.getReadme();
  }

  getReadme() {
    this.greetingService.getReadMe().subscribe({
      next: (value: any) => {
        this.readme = value.readme;
      },
      error: (err: any) => {
        console.error("Error getting readme content.", err);
      },
      complete: () => {},
    })
    ;
  }


}
