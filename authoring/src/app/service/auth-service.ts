import { Injectable } from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {HttpClient, HttpHeaders} from '@angular/common/http';
import {finalize, Observable, of} from 'rxjs';
import {UserDescriptor} from '../models/user-descriptor.model';
import {environment} from "../../environments/environment";
import {catchError, tap, map} from "rxjs/operators";

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private baseUrl: string = '';
  private refreshTokenTimeout:any;
  constructor(private route: ActivatedRoute, private router: Router, private http: HttpClient) {
    this.baseUrl = `${environment.apiUrl}`;
  }

  signin(userDescriptor: UserDescriptor): Observable<any> {
    return this.http.post<any>(this.baseUrl + '/signin/', userDescriptor, {headers: new HttpHeaders({ 'Content-Type': 'application/json' })})
      .pipe(map((resp: any) => {
        sessionStorage.setItem('user', userDescriptor.userName);
        sessionStorage.setItem('token', 'HTTP_TOKEN ' + resp.token);
        sessionStorage.setItem('user_roles', resp.roles ? resp.roles.join(','):'');
        this.startRefreshTokenTimer();
        return resp;
      }));
  }

  signup(userDescriptor: UserDescriptor): Observable<any> {
    let headers = {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
      responseType: 'text' as 'json'
    };

    return this.http.post<any>(this.baseUrl + '/signup/', userDescriptor, headers).pipe(map((resp: any) => {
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

    return this.http.post<any>(this.baseUrl + '/changePassword/', changePassword, headers).pipe(map((resp: any) => {
      return resp;
    }));
  }


  signout(): Observable<any> {
    // console.log('signout called');
    //   return this.http.post(this.baseUrl + '/signout/', {});


    return this.http.post<any>(this.baseUrl + '/logout/', {}, { withCredentials: true })
      .pipe(
        catchError(() => of(null)), // still clear local session even if server signout fails
        finalize(() => {
          console.log('signout complete');
          sessionStorage.removeItem('user');
          sessionStorage.removeItem('token');
          sessionStorage.removeItem('user_roles');
          this.stopRefreshTokenTimer();
          this.router.navigateByUrl('clientsignin');
        })
      );
  }

  isUserSignedin() {
    let userSignedIn: boolean = sessionStorage.getItem('token') !== null
    if (userSignedIn && !this.refreshTokenTimeout) {
      this.startRefreshTokenTimer();
    }
    return userSignedIn;
  }

  getSignedinUser() {
    return sessionStorage.getItem('user') as string;
  }

  getToken() {
    let token = sessionStorage.getItem('token') as string;
    return token;
  }

  private refreshToken() {
    return this.http.post<any>(this.baseUrl +`/refreshToken/`, {}, { withCredentials: true })
      .pipe(map((resp:any) => {
        // console.log('token refreshed. OLD token ' + this.getToken());
        sessionStorage.setItem('token', 'HTTP_TOKEN ' + resp.token);
        // console.log('token refreshed. NEW token ' + this.getToken());
        this.startRefreshTokenTimer();
        return resp;
      }),
      catchError(() => {
        this.handleAutoLogout();
        return of(null);
      }));
  }

  private startRefreshTokenTimer() {
    // parse json object from base64 encoded jwt token
    const jwtToken = JSON.parse(atob(this.getToken().split('.')[1]));
    this.stopRefreshTokenTimer();

    // set a timeout to refresh the token 30 seconds before it expires
    const expires = new Date(jwtToken.exp * 1000);
    // console.log('Token expires at', expires);
    const timeout = expires.getTime() - Date.now() - (30 * 1000);
    this.refreshTokenTimeout = setTimeout(() => this.refreshToken().subscribe(), timeout);
  }

  private stopRefreshTokenTimer() {
    if (this.refreshTokenTimeout)
      clearTimeout(this.refreshTokenTimeout);
  }

  private handleAutoLogout() {
    sessionStorage.removeItem('user');
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('user_roles');
    this.stopRefreshTokenTimer();
    alert('Your session expired. Please sign in again.');
    this.router.navigateByUrl('clientsignin');
  }

}
