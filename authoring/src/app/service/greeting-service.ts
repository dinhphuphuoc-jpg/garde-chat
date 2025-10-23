import { Injectable } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from "../../environments/environment"


@Injectable({
  providedIn: 'root'
})
export class GreetingService {
  serviceEndPoint: string = ''
  url: string = ''
  baseUrl: string = ''

  constructor(private http: HttpClient) {
    this.url = `${environment.apiUrl}` + this.serviceEndPoint;
    this.baseUrl = `${environment.apiUrl}`;
  }

  getAppBuildInfo(): Observable<any> {
    return this.http.get(`${this.url}/system/info` );
  }

  getReadMe(): Observable<any> {
    return this.http.get(`${this.url}/system/readme` );
  }

}
