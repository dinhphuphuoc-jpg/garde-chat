import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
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

  trainbot(rasaTrainingModel: string): Observable<any> {
    const headers = new HttpHeaders({
      'Content-Type':'application/x-yml; charset=utf-8',
      'Accept':'application/octet-stream'

    });
    return (this.http.post(
            'http://localhost:5005/model/train?save_to_default_model_directory=true&force_training=false&augmentation=50&num_threads=1',
            rasaTrainingModel,
            {observe: 'response', responseType: 'blob','headers': headers},
         ));
  }

  loadbotmodel(filename: string): Observable<any> {
    let body = {
      "model_file": "/Users/emersonborsato/rasa-bot/geninfa/models/"+filename
    }
    return (this.http.put(
        'http://localhost:5005/model',
        body
    ));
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
