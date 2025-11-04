import {Component, Input, OnInit} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {FormsModule} from '@angular/forms';

@Component({
  selector: 'chat-view-media',
  imports: [FormsModule],
  templateUrl: './chat-view-media.html',
  styleUrl: './chat-view-media.scss'
})
export class ChatViewMedia  implements OnInit {

  @Input()
  url: string = '';
  contentType: string | null = null;

  constructor(private http: HttpClient) {
  }

  ngOnInit(): void {
    // Fetch the content type of the URL
    this.getContentType(this.url);
  }

  getContentType(url: string): void {
    // Perform a HEAD request to check the content type
    this.http
      .head(url, {observe: 'response'}) // Fetch response headers
      .subscribe(
        {
          next: (response: any) => {
            const contentType = response.headers.get('Content-Type');
            this.contentType = contentType; // Store the content type
          },
          error: (e: Error) => {
            console.error('Error fetching content type:', e);
          },
          complete: () => {/*do nothing*/
          }
        }
      );
  }

  isImage(): boolean {
    return this.contentType?.startsWith('image/') || false;
  }

  isVideo(): boolean {
    return this.contentType?.startsWith('video/') || false;
  }


}
