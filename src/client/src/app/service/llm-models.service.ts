import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {ActivatedRoute, Router} from "@angular/router";
import {Observable} from "rxjs";
import {environment} from "../../environments/environment";
import {UserDescriptor} from "../models/user-descriptor.model";
import {LlmModelsDescriptor} from "../models/llm-models-descriptor.model";
import {map} from "rxjs/operators";

@Injectable({
  providedIn: 'root'
})
@Injectable()
export class LlmModelsService {
  private baseUrl: string = '';
  constructor(private route: ActivatedRoute, private router: Router, private http: HttpClient) {
    this.baseUrl = `${environment.apiUrl}` + '/llm-models/';
  }

  getAll(): Observable<LlmModelsDescriptor[]> {
    let headersParam =
      {headers: new HttpHeaders({ 'Content-Type': 'application/json' })}
    return this.http.get<LlmModelsDescriptor[]>(this.baseUrl , headersParam);
  }

  getAllByChatbot(chatbotId:string): Observable<LlmModelsDescriptor[]> {
    let headersParam =
        {headers: new HttpHeaders({ 'Content-Type': 'application/json' })}
    return this.http.get<LlmModelsDescriptor[]>(this.baseUrl + "/"+chatbotId , headersParam);
  }


  installModel(model: string): Observable<any> {
    let headersParam =
        {headers: new HttpHeaders({ 'Content-Type': 'application/json' })}

    // let modelObject =  {
    //   model: model
    // };
    return this.http.put<LlmModelsDescriptor[]>(this.baseUrl + 'install/' + model, headersParam);
  }

  uninstallModel(model: string): Observable<any> {
    let headersParam =
        {headers: new HttpHeaders({ 'Content-Type': 'application/json' })}

    return this.http.delete<LlmModelsDescriptor[]>(this.baseUrl + 'uninstall/' + model, headersParam );

  }

}