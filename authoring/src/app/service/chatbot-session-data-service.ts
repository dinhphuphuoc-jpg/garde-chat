import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders, HttpResponse} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Observable} from "rxjs";
import { saveAs } from 'file-saver';
import {SessionRegisterModel} from "../models/session-register.model";
import {RegistrationDescriptor} from "../models/registration-descriptor.model";

@Injectable({
  providedIn: 'root'
})
export class ChatbotSessionDataService {
  serviceEndPoint: string = '/bots/bot_id/sessiondata'
  url: string = ''
  baseUrl: string = ''

  constructor(private http: HttpClient) {
    this.url = `${environment.apiUrl}` + this.serviceEndPoint;
    this.baseUrl = `${environment.apiUrl}`;
  }


  getChatbotSessionData(chatbotId: string): Observable<any> {
    let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
    return this.http.get(idEdUrl + '/');
  }

  getChatbotSession(chatbotUrlId: string, chatbotSecret: string, sessionId: string): Observable<any> {
    let sessionRetrieveUrl = this.baseUrl + "/coordinator/chatbot/" + chatbotUrlId + "/session/" + sessionId;

    const headers = new HttpHeaders({
      'Chatbot-Secret': chatbotSecret,  // Add the secret to the request header
      responseType: 'text' as 'json'
    });

    return this.http.get(`${sessionRetrieveUrl}`, {headers});
  }

  registerChatbotSession(registrationDescriptor: RegistrationDescriptor): Observable<any> {
    let sessionRegisterUrl = this.baseUrl + "/coordinator/registerSession";
    let headers = {
      headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
      responseType: 'text' as 'json'
    };

    registrationDescriptor.initialData = Object.fromEntries(registrationDescriptor.initialData);
    console.log(  JSON.stringify(registrationDescriptor) );
    return this.http.post(`${sessionRegisterUrl}`, registrationDescriptor, headers);
  }


  getChatbotSessionDataComboZip(chatbotId: string): Observable<HttpResponse<Blob>> {
    let dummyFilterId: string = "AAAAA";
    let idEdUrl = this.url.replace('bot_id', chatbotId.toString());
    return this.http.get(idEdUrl + '/csv/'+ dummyFilterId, {
      observe: "response",
      responseType: 'blob',
    });
  }

  downloadFile(data: any, columnArray: any, filename = 'data') {
    let csvData = this.convertToCSV(data, columnArray);
    console.log(csvData)
    let blob = new Blob(['\ufeff' + csvData], {type: 'text/csv;charset=utf-8;'});
    let dwldLink = document.createElement("a");
    let url = URL.createObjectURL(blob);
    let isSafariBrowser = navigator.userAgent.indexOf('Safari') != -1 && navigator.userAgent.indexOf('Chrome') == -1;
    if (isSafariBrowser) {  //if Safari open in new window to save file with random filename.
      dwldLink.setAttribute("target", "_blank");
    }
    dwldLink.setAttribute("href", url);
    dwldLink.setAttribute("download", filename + ".csv");
    dwldLink.style.visibility = "hidden";
    document.body.appendChild(dwldLink);
    dwldLink.click();
    document.body.removeChild(dwldLink);
  }

  private convertToCSV(objArray: any, headerList: string[]) {
    const array = typeof objArray !== 'object' ? JSON.parse(objArray) : objArray;
    let str = '';

    // Helper to escape CSV fields
    const escapeCsv = (value: any): string => {
      if (value === null || value === undefined) return '';

      let field = String(value);

      // Escape internal quotes
      field = field.replace(/"/g, '""');

      // Quote if field contains comma, quote, or line break
      if (/[",\n\r]/.test(field)) {
        field = `"${field}"`;
      }

      return field;
    };

    // Header row
    let headerRow = 'S.No,' + headerList.map(h => escapeCsv(h)).join(',');
    str += headerRow + '\r\n';

    // Data rows
    for (let i = 0; i < array.length; i++) {
      let line = escapeCsv(i + 1); // S.No
      for (let head of headerList) {
        line += ',' + escapeCsv(array[i][head]);
      }
      str += line + '\r\n';
    }

    return str;
  }


  /**
   * Downloads chatbot session data as CSV files in a ZIP archive
   */
  downloadChatbotSessionData(chatbotId: string): void {
    this.getChatbotSessionDataComboZip(chatbotId).subscribe({
      next: (response: HttpResponse<Blob>) => {
        this.saveContentFromResponse(response);
      },
      error: (error) => {
        console.error('Error downloading CSV data:', error);
      }
    });
  }


  private saveContentFromResponse(response: HttpResponse<Blob>): void {
    // Extract content disposition header
    const contentDisposition = response.headers.get('content-disposition');

    // Extract the file name
    if (contentDisposition !== null) {
      const filename = contentDisposition
        .split(';')[1]
        .split('filename')[1]
        .split('=')[1]
        .trim()
        .match(/"([^"]+)"/)?.[1] || 'chatbot-data.zip';

      const fileContent = response.body;
      if (fileContent) {
        const blob = new Blob([fileContent], { type: 'application/octet-stream' });
        saveAs(blob, filename);
      }
    }
  }


  /**
   * Downloads individual session data as CSV file
   */
  downloadSessionCsv(chatbot: any, sessionId: string): void {
    if (!chatbot || !chatbot.properties.createSessionSecret || !sessionId) {
      alert('Error: Missing required data for session download');
      return;
    }

    this.getChatbotSession(chatbot.urlId, chatbot.properties.createSessionSecret, sessionId).subscribe({
      next: (chatbotSession: any) => {
        const transcriptData = this.transformSessionToTableData(chatbotSession);
        const columns = ['sessionId', 'source', 'timestamp', 'text', 'payload', 'buttons', 'mediaId'];
        const filename = `${chatbot.title}_session_${sessionId}`;

        // Reuse existing downloadFile method
        this.downloadFile(transcriptData, columns, filename);
      },
      error: (err: any) => {
        let errorMessage: string = 'Error loading the chatbot session for download';
        if (err.headers && err.headers.get('chatbot-error-message')) {
          errorMessage = err.headers.get('chatbot-error-message');
        }
        alert(errorMessage);
      }
    });
  }


  private transformSessionToTableData(chatbotSession: any): any[] {
    const tableData: any[] = [];

    if (chatbotSession.transcript && chatbotSession.transcript.entries) {
      for (const entry of chatbotSession.transcript.entries) {
        tableData.push({
          sessionId: chatbotSession.sessionId,
          source: entry.source,
          timestamp: this.getStringDateFromMillis(entry.datetimeMillis),
          text: entry.content?.text || '',
          payload: entry.content?.payload ? JSON.stringify(entry.content.payload) : '',
          buttons: entry.content?.buttons ? JSON.stringify(entry.content.buttons) : '',
          mediaId: entry.content?.mediaId || ''
        });
      }
    }

    return tableData;
  }


  private getStringDateFromMillis(millis: number): string {
    if (!millis) return '';
    // Match backend logic: Date.from(Instant.ofEpochMilli(millis)).toString()
    const date = new Date(millis);
    return date.toString(); // Produces format like "Mon Jan 01 2024 10:00:00 GMT-0700 (MST)"
  }


}
