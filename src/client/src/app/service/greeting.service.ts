import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import {environment} from "../../environments/environment";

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

  // getByUserRole(): Observable<string>{
  //   return this.http.get<string>(this.baseUrl + '/greet/user');
  // }
  //
  // getByAdminRole(): Observable<any>{
  //   return this.http.get<any>(this.baseUrl + '/greet/admin', {responseType: 'text' as 'json'}).pipe(map((resp) => {
  //     return resp;
  //   }));
  // }
  //
  // getByUserOrAdminRole(): Observable<any>{
  //   return this.http.get<any>(this.baseUrl + '/greet/userOrAdmin', {responseType: 'text' as 'json'}).pipe(map((resp) => {
  //     return resp;
  //   }));
  // }
  //
  // getByAnonymousRole(): Observable<any>{
  //   return this.http.get<any>(this.baseUrl + '/greet/anonymous', {responseType: 'text' as 'json'}).pipe(map((resp) => {
  //     return resp;
  //   }));
  // }

}