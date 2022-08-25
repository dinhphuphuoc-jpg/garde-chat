import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {ActivatedRoute, Router} from "@angular/router";
import { map } from 'rxjs/operators';
import {BehaviorSubject, Observable} from "rxjs";
import {environment} from "../../environments/environment";
import {UserDescriptor} from "../models/user-descriptor.model";


@Injectable({
  providedIn: 'root'
})
@Injectable()
export class AuthService {
  private baseUrl: string = '';

  private userSubject: BehaviorSubject<UserDescriptor>;
  public user: Observable<UserDescriptor>;


  constructor(private route: ActivatedRoute, private router: Router, private http: HttpClient) {
    this.baseUrl = `${environment.apiUrl}`;
    let emptyUser: UserDescriptor = {
      enabled: false,
      id: -1,
      roles: [],
      userName: '',
      userPwd: ''
    };

    this.userSubject = new BehaviorSubject<UserDescriptor>(emptyUser);
    this.user = this.userSubject.asObservable();
  }

  signin(userDescriptor: UserDescriptor): Observable<any> {
    return this.http.post<any>(this.baseUrl + '/signin', userDescriptor, {headers: new HttpHeaders({ 'Content-Type': 'application/json' })}).pipe(map((resp: any) => {
      sessionStorage.setItem('user', userDescriptor.userName);
      sessionStorage.setItem('token', 'HTTP_TOKEN ' + resp.token);
      return resp;
    }));
  }

  signup(userDescriptor: UserDescriptor): Observable<any> {
    let headers = {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
      responseType: 'text' as 'json'
    };

    return this.http.post<any>(this.baseUrl + '/signup', userDescriptor, headers).pipe(map((resp: any) => {
      return resp;
    }));
  }

  changePassword(newPassword: string): Observable<any> {
    let headers = {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
      responseType: 'text' as 'json'
    };

    let changePassword = {
      newPassword: newPassword
    }

    return this.http.post<any>(this.baseUrl + '/changePassword', changePassword, headers).pipe(map((resp: any) => {
      return resp;
    }));
  }


  signout() {
    sessionStorage.removeItem('user');
    sessionStorage.removeItem('token');

    this.router.navigateByUrl('clientsignin');
  }

  isUserSignedin() {
    return sessionStorage.getItem('token') !== null;
  }

  getSignedinUser() {
    return sessionStorage.getItem('user') as string;
  }

  getToken() {
    let token = sessionStorage.getItem('token') as string;
    return token;
  }

}