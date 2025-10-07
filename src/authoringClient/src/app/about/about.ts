import { Component } from '@angular/core';
import {MarkdownComponent} from 'ngx-markdown';
import {GreetingService} from '../service/greeting-service';

@Component({
  selector: 'app-about',
  imports: [MarkdownComponent],
  templateUrl: './about.html',
  styleUrl: './about.scss'
})
export class About {
  readme: string | undefined;

  constructor(private greetingService: GreetingService) {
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
