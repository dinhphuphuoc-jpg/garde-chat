import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders, HttpResponse} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Observable} from "rxjs";
import {VideoViewingEvent} from "../models/video-viewing-event.model";

@Injectable({
  providedIn: 'root'
})
export class VideoViewingLogService {
  serviceEndPoint: string = '/videoViewingLog/event'
  url: string = ''
  baseUrl: string = ''

  constructor(private http: HttpClient) {
    this.url = `${environment.apiUrl}` + this.serviceEndPoint;
    this.baseUrl = `${environment.apiUrl}`;
  }


  addEvent(viewingEvent: VideoViewingEvent): Observable<any> {
    return (this.http.post(`${this.url}`, viewingEvent) as Observable<number>);
  }
}
