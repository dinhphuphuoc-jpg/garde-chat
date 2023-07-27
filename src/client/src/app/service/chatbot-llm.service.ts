import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Observable} from "rxjs";

import {ChatbotLlm} from "../models/chatbot-llm.model";

@Injectable({
    providedIn: 'root'
})
export class ChatbotLlmService {
    serviceEndPoint: string = '/bots/bot_id/llm'
    url: string = ''
    baseUrl: string = ''

    constructor(private http: HttpClient) {
        this.url = `${environment.apiUrl}` + this.serviceEndPoint;
        this.baseUrl = `${environment.apiUrl}`;
    }


    getChatbotLlm(chatbotId: number): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        return this.http.get(idEdUrl + '/');
    }

    createLlm(chatbotId: number, chatbotLlm: ChatbotLlm): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        return this.http.post(idEdUrl + '/', chatbotLlm, {headers: new HttpHeaders({ 'Content-Type': 'application/json' })});
    }

    updateLlm(chatbotId: number, chatbotLlm: ChatbotLlm): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        let headers = {
            headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
            responseType: 'text' as 'json'
        };

        return this.http.put(idEdUrl + '/' +chatbotLlm.id, chatbotLlm, headers);
    }


    deleteLlm(chatbotId: number, chatbotLlm: ChatbotLlm): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        let headers = {
            headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
            responseType: 'text' as 'json'
        };

        return this.http.delete(idEdUrl + '/' +chatbotLlm.id, headers);
    }



}
