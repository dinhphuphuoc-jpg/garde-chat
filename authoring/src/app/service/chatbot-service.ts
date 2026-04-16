import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders, HttpResponse} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Chatbot} from "../models/chatbot.model";
import {Observable} from "rxjs";
import {Language} from "../models/language.model";
import {catchError} from 'rxjs/operators';
import {LlmModelConfig} from '../models/llm-model-config.model';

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

  getBots(): Observable<any> {
    return this.http.get(`${this.url}`);
  }


  exportChatbotJson(id: string): Observable<HttpResponse<Blob>> {
    let treatedUrl = `${this.url}/${id}/export`.replace("//", "/");
    return this.http.get(treatedUrl, {
      observe: "response",
      responseType: 'blob',
    });
  }

  importChatbot(id: string, fileContentToImport: any): Observable<any> {
    let treatedUrl = `${this.url}/${id}/import`.replace("//", "/");
    return this.http.put(treatedUrl, fileContentToImport);
  }

  getBotById(id: string): Observable<any> {
    let treatedUrl = `${this.url}/${id}`.replace("//", "/");
    return this.http.get(treatedUrl);
  }

  getSupportedLanguages(): Observable<Language[]> {
    let treatedUrl = `${this.url}/supported-languages`.replace("//", "/");
    return (this.http.get(treatedUrl) as Observable<Language[]>);
  }


  addBot(bot: Chatbot): Observable<string> {
    return (this.http.post(`${this.url}`, bot) as Observable<string>);
  }

  saveBot(bot: Chatbot): Observable<string> {
    return (this.http.put(`${this.url}${bot.id}`, bot) as Observable<string>);
  }

  saveBotHeader(bot: Chatbot): Observable<string> {
    return (this.http.put(`${this.url}${bot.id}/header/`, bot) as Observable<string>);
  }


  registerSession(data: any): Observable<any> {
    let registerUrl = this.baseUrl + '/coordinator/registerSession';
    return this.http.post(registerUrl, data);
  }

  updateLocalLLMConfigs(botId: string, data: LlmModelConfig[]): Observable<any> {
    return (this.http.put(`${this.url}${botId}/local-llm-configs`, data) as Observable<any>);
  }

  getLocalLLMConfigs(botId: string): Observable<LlmModelConfig[]> {
    return (this.http.get(`${this.url}${botId}/local-llm-configs`) as Observable<LlmModelConfig[]>);
  }

  getCombinedLLMConfigs(botId: string): Observable<LlmModelConfig[]> {
    return (this.http.get(`${this.url}${botId}/combined-llm-configs`) as Observable<LlmModelConfig[]>);
  }



}
