import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import {AuthService} from './auth-service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  // Use the `inject` function to get services when using functional providers.
  const authService = inject(AuthService);

  // Check if the user is signed in and inject the token into the headers.
  if (authService.isUserSignedin() && authService.getToken()) {
    const chatbotSecret: string | null = req.headers.get('Chatbot-Secret');
    const clonedRequest = req.clone({
      headers: req.headers
        .set('Authorization', authService.getToken())
        .set('Chatbot-Secret', chatbotSecret || '')
    });

    return next(clonedRequest).pipe(
      catchError(err => {
        if (err instanceof HttpErrorResponse && err.status === 401) {
          console.error(err);
          // Prevent automatic logout for some routes
          if (!(err.url?.endsWith('/user/') || err.url?.endsWith('/ollama-mgmnt/'))) {
            authService.signout();
          }
        }
        return throwError(err);
      })
    );
  }

  // If no authentication is needed, continue with the original request.
  return next(req);
};
