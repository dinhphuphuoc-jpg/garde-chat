import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Chatbot} from "../models/chatbot.model";
import {Observable} from "rxjs";
import {Language} from "../models/language.model";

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
