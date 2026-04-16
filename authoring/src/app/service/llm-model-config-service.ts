import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {ActivatedRoute, Router} from "@angular/router";
import {Observable} from "rxjs";
import {environment} from "../../environments/environment";
import {LlmModelConfig} from '../models/llm-model-config.model';

@Injectable({
  providedIn: 'root'
})
@Injectable()
export class LlmModelConfigService {
  private baseUrl: string = '';
  constructor(private route: ActivatedRoute, private router: Router, private http: HttpClient) {
    this.baseUrl = `${environment.apiUrl}/llmconfig/`;
  }

  getAll(): Observable<LlmModelConfig[]> {
    let headersParam =
      {headers: new HttpHeaders({ 'Content-Type': 'application/json' })}
    return this.http.get<LlmModelConfig[]>(this.baseUrl , headersParam);
  }


  getById(id: string): Observable<LlmModelConfig> {
    return this.http.get<LlmModelConfig>(`${this.baseUrl}${id}`, {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' })
    });
  }

  delete(id: string): Observable<any> {
    return this.http.delete(`${this.baseUrl}${id}`, {
      headers: new HttpHeaders({'Content-Type': 'application/json'}),
      responseType: 'text'
    });
  }

  create(llmModelConfig: LlmModelConfig) {
    return this.http.post(this.baseUrl, llmModelConfig, {
      headers: new HttpHeaders({'Content-Type': 'application/json'}),
      responseType: 'text'
    })
  }

  update(llmModelConfig: LlmModelConfig) {
    return this.http.put(`${this.baseUrl}${llmModelConfig.id}`, llmModelConfig, {
      headers: new HttpHeaders({'Content-Type': 'application/json'}),
      responseType: 'text'
    });
  }

}
