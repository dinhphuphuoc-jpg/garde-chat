import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Observable} from "rxjs";

import {ChatbotKnowledge} from "../models/chatbot-knowledge.model";

@Injectable({
    providedIn: 'root'
})
export class ChatbotKnowledgeService {
    serviceEndPoint: string = '/bots/bot_id/knowledge'
    url: string = ''
    baseUrl: string = ''

    constructor(private http: HttpClient) {
        this.url = `${environment.apiUrl}` + this.serviceEndPoint;
        this.baseUrl = `${environment.apiUrl}`;
    }


    getChatbotKnowledgeById(chatbotId: number, knowledgeId: string): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        return this.http.get(idEdUrl + '/' + knowledgeId);
    }

    getChatbotKnowledge(chatbotId: number): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        return this.http.get(idEdUrl + '/');
    }

    createKnowledge(chatbotId: number, chatbotKnowledge: ChatbotKnowledge): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        return this.http.post(idEdUrl + '/', chatbotKnowledge, {headers: new HttpHeaders({ 'Content-Type': 'application/json' })});
    }

    updateKnowledge(chatbotId: number, chatbotKnowledge: ChatbotKnowledge): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        let headers = {
            headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
            responseType: 'text' as 'json'
        };

        return this.http.put(idEdUrl + '/' +chatbotKnowledge.id, chatbotKnowledge, headers);
    }


    deleteKnowledge(chatbotId: number, chatbotKnowledge: ChatbotKnowledge): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        let headers = {
            headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
            responseType: 'text' as 'json'
        };
        return this.http.delete(idEdUrl + '/' +chatbotKnowledge.id, headers);
    }



}
