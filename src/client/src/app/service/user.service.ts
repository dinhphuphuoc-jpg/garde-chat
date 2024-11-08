import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {ActivatedRoute, Router} from "@angular/router";
import {Observable} from "rxjs";
import {environment} from "../../environments/environment";
import {UserDescriptor} from "../models/user-descriptor.model";

@Injectable({
  providedIn: 'root'
})
@Injectable()
export class UserService {
  private baseUrl: string = '';
  constructor(private route: ActivatedRoute, private router: Router, private http: HttpClient) {
    this.baseUrl = `${environment.apiUrl}` + '/user/';
  }

  getAll(): Observable<UserDescriptor[]> {
    return this.http.get<UserDescriptor[]>(this.baseUrl , {headers: new HttpHeaders({ 'Content-Type': 'application/json' })});
  }

  createUser(user: UserDescriptor): Observable<any> {
    let url = this.baseUrl ;
    return this.http.post(url, user);
  }

  updateUser(user: UserDescriptor): Observable<any> {
    let url = this.baseUrl + user.id;
    return this.http.put(url, user);
  }

  updateCustodianShip(user: UserDescriptor): Observable<any> {
    let url = this.baseUrl + user.id + '/custodianset/';
    return this.http.put(url, user.chatbotCustodianSet);
  }


  changePassword(user: UserDescriptor, newPassword: string): Observable<any> {
    let url = this.baseUrl + user.id +'/newPassword/';
    let body = {
      newPassword: newPassword
    }
    return this.http.put(url, body);
  }


}