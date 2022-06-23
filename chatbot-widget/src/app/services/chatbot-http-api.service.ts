import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";

@Injectable({
  providedIn: 'root'
})

export class ChatbotHttpApiService {
  constructor(private httpClient: HttpClient ) { }

  public post(url: string, data: any, options?: any): Observable<any> {
    return this.httpClient.post(url, data, options);
  }


  public register(url: string, data: any): Observable<any> {
    return this.httpClient.post(url, data, {responseType: 'text'});
  }

  public launch(url: string): Observable<any> {
    return this.httpClient.get(url, {responseType: 'text'});
  }
}
