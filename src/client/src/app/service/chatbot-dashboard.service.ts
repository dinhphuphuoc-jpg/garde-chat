import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ChatbotDashboardService {
  private baseUrl: string = environment.apiUrl;

  constructor(private http: HttpClient) { }

  /**
   * Get session count by date for all chatbots (admin only)
   */
  getSessionCountByDate(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/dashboard/sessions/count-by-date`);
  }

  /**
   * Get session count by date for chatbots owned by the current user
   */
  getSessionCountByDateForAuthor(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/dashboard/sessions/count-by-date/author`);
  }
}
