import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Chatbot} from "../models/chatbot.model";
import {Observable} from "rxjs";
import {Language} from "../models/language.model";

@Injectable({
  providedIn: 'root'
})
export class ChatbotService {
  serviceEndPoint: string = '/bots/'
  url: string = ''
  baseUrl: string = ''

  constructor(private http: HttpClient) {
    this.url = `${environment.apiUrl}` + this.serviceEndPoint;
    this.baseUrl = `${environment.apiUrl}`;
  }

  trainbot(chatbotId: number, rasaTrainingModel: string): Observable<any> {
    let treatedUrl = `${this.url}/${chatbotId}/train`.replace("//", "/");
    return (this.http.post(treatedUrl, rasaTrainingModel) as Observable<number>);
  }

  getBots(): Observable<any> {
    return this.http.get(`${this.url}`);
  }

  getBotById(id: number): Observable<any> {
    let treatedUrl = `${this.url}/${id}`.replace("//", "/");
    return this.http.get(treatedUrl);
  }

  getSupportedLanguages(): Observable<Language[]> {
    let treatedUrl = `${this.url}/supported-languages`.replace("//", "/");
    return (this.http.get(treatedUrl) as Observable<Language[]>);
  }


  addBot(bot: Chatbot): Observable<number> {
    return (this.http.post(`${this.url}`, bot) as Observable<number>);
  }

  deleteBot(id: number): Observable<any> {
    let treatedUrl = `${this.url}/${id}`.replace("//", "/");
    return this.http.delete(treatedUrl, {responseType: 'text'});
  }

  registerSession(data: any): Observable<any> {
    let registerUrl = this.baseUrl + '/coordinator/registerSession';
    return this.http.post(registerUrl, data);
  }

  launch(chatbotSessionId: string): Observable<any> {
    let launchUrl: string = this.baseUrl + '/coordinator/launch/' + chatbotSessionId;
    return this.http.get(launchUrl);
  }
}
