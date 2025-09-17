import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Observable} from "rxjs";
import {ChatbotAiAssistant} from "../models/chatbot-ai-assistant.model";


@Injectable({
    providedIn: 'root'
})
export class ChatbotAiAssistantService {
    serviceEndPoint: string = '/bots/bot_id/ai-assistant/'
    url: string = ''
    baseUrl: string = ''

    constructor(private http: HttpClient) {
        this.url = `${environment.apiUrl}` + this.serviceEndPoint;
        this.baseUrl = `${environment.apiUrl}`;
    }


    getChatbotAiAssistantById(chatbotId: string, assistantId: string): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        return this.http.get(idEdUrl + assistantId);
    }

    getChatbotAiAssistant(chatbotId: string): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        return this.http.get(idEdUrl);
    }

    createAiAssistant(chatbotId: string, chatbotAiAssistant: ChatbotAiAssistant): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        return this.http.post(idEdUrl, chatbotAiAssistant, {headers: new HttpHeaders({ 'Content-Type': 'application/json' })});
    }

    testAiAssistant(chatbotId: string, contentPayload: any): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString()) + "testchat/";
        return this.http.post(idEdUrl, contentPayload, {headers: new HttpHeaders({ 'Content-Type': 'application/json' })});
    }

    loadAiAssistantChatHx(chatbotId: string, chatbotAiAssistantId: string): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString()) + chatbotAiAssistantId + "/sessions/";
        return this.http.get(idEdUrl, {headers: new HttpHeaders({ 'Content-Type': 'application/json' })});
    }



    updateAiAssistant(chatbotId: string, chatbotAiAssistant: ChatbotAiAssistant): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        let headers = {
            headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
            responseType: 'text' as 'json'
        };

        return this.http.put(idEdUrl + chatbotAiAssistant.id, chatbotAiAssistant, headers);
    }


    deleteAiAssistant(chatbotId: string, chatbotAiAssistant: ChatbotAiAssistant): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        let headers = {
            headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
            responseType: 'text' as 'json'
        };
        return this.http.delete(idEdUrl + chatbotAiAssistant.id, headers);
    }



}
