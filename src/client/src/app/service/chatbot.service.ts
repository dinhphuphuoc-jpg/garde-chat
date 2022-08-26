import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Chatbot} from "../models/chatbot.model";
import {Observable} from "rxjs";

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

  trainbot(rasaServerUrl: string, rasaTrainingModel: string): Observable<any> {
    const headers = new HttpHeaders({
      'Content-Type':'application/x-yml; charset=utf-8',
      'Accept':'application/octet-stream'

    });
    return (this.http.post(
            rasaServerUrl + '/model/train?save_to_default_model_directory=true&force_training=false&augmentation=50&num_threads=1',
            rasaTrainingModel,
            {observe: 'response', responseType: 'blob','headers': headers},
         ));
  }

  loadbotmodel(rasaServerUrl: string, filename: string): Observable<any> {
    let body = {
      "model_file": "/Users/emersonborsato/rasa-bot/geninfa/models/"+filename
    }
    return (this.http.put(
        rasaServerUrl + '/model',
        body
    ));
  }


  getBots(): Observable<any> {
    return this.http.get(`${this.url}`);
  }

  getBotById(id: number): Observable<any> {
    return this.http.get(`${this.url}/${id}`);
  }

  addBot(bot: Chatbot): Observable<number> {
    return (this.http.post(`${this.url}`, bot) as Observable<number>);
  }

  deleteBot(id: number): Observable<any> {
    return this.http.delete(`${this.url}/${id}`, {responseType: 'text'});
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
