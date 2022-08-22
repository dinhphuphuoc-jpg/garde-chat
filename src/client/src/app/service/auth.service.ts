import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {ActivatedRoute, Router} from "@angular/router";
import { map } from 'rxjs/operators';
import {Observable} from "rxjs";
import {environment} from "../../environments/environment";

export interface Request {
  userName: string;
  userPwd: string;
  roles?: string[];
}


@Injectable({
  providedIn: 'root'
})
@Injectable()
export class AuthService {
  private baseUrl: string = '';
  constructor(private route: ActivatedRoute, private router: Router, private http: HttpClient) {
    this.baseUrl = `${environment.apiUrl}`;
  }

  signin(request: Request): Observable<any> {
    return this.http.post<any>(this.baseUrl + '/signin', request, {headers: new HttpHeaders({ 'Content-Type': 'application/json' })}).pipe(map((resp: any) => {
      sessionStorage.setItem('user', request.userName);
      sessionStorage.setItem('token', 'HTTP_TOKEN ' + resp.token);
      return resp;
    }));
  }

  signup(request: Request): Observable<any> {
    let headers = {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
      responseType: 'text' as 'json'
    };

    return this.http.post<any>(this.baseUrl + '/signup', request, headers).pipe(map((resp: any) => {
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