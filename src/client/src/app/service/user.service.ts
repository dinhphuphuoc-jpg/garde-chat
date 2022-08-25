import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {ActivatedRoute, Router} from "@angular/router";
import {Observable} from "rxjs";
import {environment} from "../../environments/environment";
import {Request} from "../models/request.model";

@Injectable({
  providedIn: 'root'
})
@Injectable()
export class UserService {
  private baseUrl: string = '';
  constructor(private route: ActivatedRoute, private router: Router, private http: HttpClient) {
    this.baseUrl = `${environment.apiUrl}`;
  }

  getAll(): Observable<Request[]> {
    return this.http.get<Request[]>(this.baseUrl + '/user', {headers: new HttpHeaders({ 'Content-Type': 'application/json' })});
  }

  createUser(user: Request): Observable<any> {
    let url = this.baseUrl + '/user';
    return this.http.post(url, user);
  }

  updateUser(user: Request): Observable<any> {
    let url = this.baseUrl + '/user/' + user.id;
    return this.http.put(url, user);
  }

  changePassword(user: Request, newPassword: string): Observable<any> {
    let url = this.baseUrl + '/user/' + user.id +'/newPassword';
    let body = {
      newPassword: newPassword
    }
    return this.http.put(url, body);
  }


}