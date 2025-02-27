import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent, HttpHeaders, HttpErrorResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { AuthService } from './auth.service';

@Injectable()
export class HttpInterceptorService implements HttpInterceptor {

  constructor(private authService: AuthService) { }

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    if (this.authService.isUserSignedin() && this.authService.getToken()) {
      const chatbotSecret: string | null = req.headers.get('Chatbot-Secret');
      const request = req.clone({
        headers: new HttpHeaders({
           // ...req.headers,
          'Authorization': this.authService.getToken(),
          'Chatbot-Secret': chatbotSecret ? chatbotSecret : '',
        })
      });
      return next.handle(request).pipe(
          catchError(err => {
            if(err instanceof HttpErrorResponse && err.status === 401) {
                console.log(err);
                if (!(err.url?.endsWith("/user/") || err.url?.endsWith("/llm-models/"))) //this if is so the user does not get kicked out when they click on users link and they are not authorized for that.
                    this.authService.signout();
            }
            return throwError(err);
          })
      );
    }

    return next.handle(req);
  }

}