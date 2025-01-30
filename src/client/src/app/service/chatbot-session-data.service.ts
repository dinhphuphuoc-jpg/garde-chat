import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders, HttpResponse} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Observable} from "rxjs";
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


    getChatbotSessionData(chatbotId: number): Observable<any> {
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


    getChatbotSessionDataComboZip(chatbotId: number): Observable<HttpResponse<Blob>> {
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

    private convertToCSV(objArray: any, headerList: []) {
        let array = typeof objArray != 'object' ? JSON.parse(objArray) : objArray;
        let str = '';
        let row = 'S.No,';

        for (let index in headerList) {
            row += headerList[index] + ',';
        }
        row = row.slice(0, -1);
        str += row + '\r\n';
        for (let i = 0; i < array.length; i++) {
            let line = (i + 1) + '';
            for (let index in headerList) {
                let head = headerList[index];

                line += ',' + array[i][head];
            }
            str += line + '\r\n';
        }
        return str;
    }

}
