import {
    AfterViewInit, ChangeDetectorRef,
    Component,
    ElementRef,
    HostListener,
    Input,
    OnInit,
    QueryList,
    ViewChild,
    ViewChildren,
} from '@angular/core'
import {Subject} from 'rxjs'
import {fadeIn, fadeInOut} from '../animations'
import {ChatbotHttpApiService} from "../../service/chatbot-http-api.service";
import {ActivatedRoute} from "@angular/router";
import {environment} from "../../../environments/environment";
import {VideoViewingEvent} from "../../models/video-viewing-event.model";
import {VideoViewingLogService} from "../../service/video-viewing-log.service";
import {YoutubeDialogComponent} from "../youtube-dialog/youtube-dialog.component";
import {MatDialog, MatDialogRef} from "@angular/material/dialog";
import {UserDescriptor} from "../../models/user-descriptor.model";
import {DialogRef} from "@angular/cdk/dialog";
import {HttpClient} from "@angular/common/http";
import {MatTableDataSource} from "@angular/material/table";

@Component({
    selector: 'chat-view-media',
    templateUrl: './chat-view-media.component.html',
    styleUrls: ['./chat-view-media.component.css'],
})
export class ChatViewMediaComponent implements OnInit {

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
