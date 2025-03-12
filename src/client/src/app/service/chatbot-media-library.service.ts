import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Chatbot} from "../models/chatbot.model";
import {Observable} from "rxjs";
import {Language} from "../models/language.model";
import {ChatbotMedia} from "../models/chatbot-media.model";

@Injectable({
    providedIn: 'root'
})
export class ChatbotMediaLibraryService {
    serviceEndPoint: string = '/bots/bot_id/media'
    url: string = ''
    baseUrl: string = ''

    constructor(private http: HttpClient) {
        this.url = `${environment.apiUrl}` + this.serviceEndPoint;
        this.baseUrl = `${environment.apiUrl}`;
    }


    getChatbotMediaLibrary(chatbotId: string): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        return this.http.get(idEdUrl);
    }

    createMedia(chatbotId: string, chatbotMedia: ChatbotMedia): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        return this.http.post(idEdUrl + '/', chatbotMedia, {headers: new HttpHeaders({ 'Content-Type': 'application/json' })});
    }

    updateMedia(chatbotId: string, chatbotMedia: ChatbotMedia): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        let headers = {
            headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
            responseType: 'text' as 'json'
        };

        return this.http.put(idEdUrl + '/' +chatbotMedia.id, chatbotMedia, headers);
    }


    deleteMedia(chatbotId: string, chatbotMedia: ChatbotMedia): Observable<any> {
        let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
        let headers = {
            headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
            responseType: 'text' as 'json'
        };

        return this.http.delete(idEdUrl + '/' +chatbotMedia.id, headers);
    }



}
