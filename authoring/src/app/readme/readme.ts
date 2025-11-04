import { Component } from '@angular/core';
import {MarkdownComponent} from "ngx-markdown";
import {MatCardModule} from "@angular/material/card";
import {GreetingService} from '../service/greeting-service';
import {SharedMaterialModule} from '../shared-material.module';

@Component({
  selector: 'app-readme',
    imports: [
        MarkdownComponent,
        MatCardModule,
      SharedMaterialModule,
    ],
  templateUrl: './readme.html',
  styleUrl: './readme.scss'
})
export class Readme {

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
        this.readme = "Error getting readme content."
      },
      complete: () => {},
    })
    ;
  }

}
