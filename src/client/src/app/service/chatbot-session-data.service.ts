import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Chatbot} from "../models/chatbot.model";
import {Observable} from "rxjs";
import {Language} from "../models/language.model";

@Injectable({
  providedIn: 'root'
})
export class ChatbotSessionDataService {
  serviceEndPoint: string = '/bots/bot_id/sessiondata'
  url: string = ''
  baseUrl: string = ''

  constructor(private http: HttpClient) {
    this.url = `${environment.apiUrl}` + this.serviceEndPoint;
    this.baseUrl = `${environment.apiUrl}`;
  }


  getChatbotSessionData(chatbotId: number): Observable<any> {
    let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
    return this.http.get(idEdUrl + '/');
  }


}
