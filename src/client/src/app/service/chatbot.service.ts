import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {environment} from "../../environments/environment";
import {Chatbot} from "../models/chatbot.model";
import {ChatNode} from "../models/chat-node.model";

@Injectable({
  providedIn: 'root'
})
export class ChatbotService {

  serviceEndPoint: string = '/bots/'
  url: string = ''

  constructor(private http: HttpClient) {
    this.url = `${environment.apiUrl}` + this.serviceEndPoint;
  }


  getBots(): Observable<any> {
    return this.http.get(`${this.url}`);
  }

  addBot(bot: Chatbot): Observable<Chatbot> {
    return (this.http.post(`${this.url}`, bot) as Observable<Chatbot>);
  }

  deleteBot(id: number): Observable<any> {
    return this.http.delete(`${this.url}/${id}`, {responseType: 'text'});
  }
}
