import { Component, OnInit } from '@angular/core';
import {GreetingService} from "../service/greeting.service";

@Component({
  selector: 'readme',
  templateUrl: './readme.component.html',
  styleUrls: ['./readme.component.scss']
})
export class ReadmeComponent implements OnInit {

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
        this.readme = "Error getting readme content."
      },
      complete: () => {},
    })
    ;
  }


}
