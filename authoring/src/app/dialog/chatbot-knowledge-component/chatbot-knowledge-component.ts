import {Component, Inject, OnInit} from '@angular/core';
import {SharedMaterialModule} from '../../shared-material.module';
import {FormsModule} from '@angular/forms';
import {ChatbotKnowledge} from '../../models/chatbot-knowledge.model';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material/dialog';
import {ChatbotKnowledgeService} from '../../service/chatbot-knowledge-service';
import {SnackbarService} from '../../service/snackbar-service';
import {LiveKnowledgeProperties} from '../../models/live-knowledge-properties.model';
import {ApiRequestInput} from '../../models/api-request-input.model';
import {ParamEntry} from '../../models/param-entry.model';
import {JsonEditor} from '../../json-editor/json-editor';

@Component({
  selector: 'app-chatbot-knowledge-component',
  imports: [SharedMaterialModule, FormsModule, JsonEditor],
  templateUrl: './chatbot-knowledge-component.html',
  styleUrl: './chatbot-knowledge-component.scss'
})
export class ChatbotKnowledgeComponent  implements OnInit {
  chatbotKnowledge: ChatbotKnowledge;
  isValidKnowledgeName: boolean = true;
  okButtonEnabled: boolean = false;
  loading: boolean = false;
  maxAgeUnit: 'NO_MAX' | 'WEEKS' | 'DAYS' | 'HOURS' | 'MINUTES' | undefined;
  maxAge: number = 0;


  constructor(public dialogRef: MatDialogRef<ChatbotKnowledgeComponent>,
              private knowledgeService: ChatbotKnowledgeService,
              private snackbarService: SnackbarService,
              @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.chatbotKnowledge = data.chatbotKnowledge;
    if (this.chatbotKnowledge.id) {
      this.loading = true;
      this.knowledgeService.getChatbotKnowledgeById(data.chatbotKnowledge.chatbotId, data.chatbotKnowledge.id).subscribe({
        next: (value: ChatbotKnowledge) => {
          this.chatbotKnowledge = value;
          this.loading = false;
        },
        error: (err: any) => {
          console.log(err);
          this.loading = false;
        },
        complete: () => {
        },
      });
    }
  }

  computeMaxAge() {
    const liveKnowledgeProperties : LiveKnowledgeProperties = this.chatbotKnowledge.liveKnowledgeProperties;
    switch (this.maxAgeUnit) {
      case 'NO_MAX':
        liveKnowledgeProperties.maxAgeMinutes = 0;
        break;
      case 'WEEKS':
        liveKnowledgeProperties.maxAgeMinutes = this.maxAge * 10080;
        break;
      case 'DAYS':
        liveKnowledgeProperties.maxAgeMinutes = this.maxAge * 1440;
        break;
      case 'HOURS':
        liveKnowledgeProperties.maxAgeMinutes = this.maxAge * 60;
        break;
      case 'MINUTES':
        liveKnowledgeProperties.maxAgeMinutes = this.maxAge;
        break;
      default:
        liveKnowledgeProperties.maxAgeMinutes = 0;
        break;
    }
  }

  renderMaxAge() {
    const liveKnowledgeProperties : LiveKnowledgeProperties = this.chatbotKnowledge.liveKnowledgeProperties;
    if (liveKnowledgeProperties.maxAgeMinutes <= 0) {
      this.maxAgeUnit = 'NO_MAX';
      this.maxAge = 0;
      return;
    }

    if ( liveKnowledgeProperties.maxAgeMinutes % 10080 === 0) {
      this.maxAgeUnit = 'WEEKS';
      this.maxAge = liveKnowledgeProperties.maxAgeMinutes / 10080;
      return;
    } else if ( liveKnowledgeProperties.maxAgeMinutes % 1440 === 0) {
      this.maxAgeUnit = 'DAYS';
      this.maxAge = liveKnowledgeProperties.maxAgeMinutes / 1440;
    } else if ( liveKnowledgeProperties.maxAgeMinutes % 60 === 0) {
      this.maxAgeUnit = 'HOURS';
      this.maxAge = liveKnowledgeProperties.maxAgeMinutes / 60;
    } else {
      this.maxAgeUnit = 'MINUTES';
      this.maxAge = liveKnowledgeProperties.maxAgeMinutes;
    }
  }

  addHttpHeaderParam() {
    if (!this.chatbotKnowledge.liveKnowledgeProperties.apiRequestInput.headers)
      this.chatbotKnowledge.liveKnowledgeProperties.apiRequestInput.headers = [];
    let headerName: string | null = prompt('Enter the header name', '');
    let apiRequestInput: ApiRequestInput = this.chatbotKnowledge.liveKnowledgeProperties.apiRequestInput;
    if (headerName === null || headerName.trim().length === 0)
      return;
    if (!!apiRequestInput.headers?.find( param => param.name === headerName)) {
      this.snackbarService.openSnackBar('Header name already exists', 'error');
      return;
    }
    // @ts-ignore
    apiRequestInput.headers.push({name: headerName});
  }


  removeHttpHeaderParam(param: string | undefined) {
    const apiRequestInput: ApiRequestInput = this.chatbotKnowledge.liveKnowledgeProperties.apiRequestInput;
    if (!apiRequestInput || !apiRequestInput.headers || !param)
      return;

    this.removeParamFromArray(apiRequestInput.headers, param);
  }

  removeParamFromArray(array: ParamEntry[], param: string ) {
    let index: number = -1;
    for (let i: number = 0; i < array.length; i ++) {
      if (array[i].name === param) {
        index = i;
        break;
      }

    }
    if (index === -1)
      return;
    array.splice(index, 1);

  }

  addHttpQueryParam() {
    if (!this.chatbotKnowledge.liveKnowledgeProperties.apiRequestInput.queryParams)
      this.chatbotKnowledge.liveKnowledgeProperties.apiRequestInput.queryParams = []
    let queryParamName: string | null = prompt('Enter the query param name', '');
    if (queryParamName === null || queryParamName.trim().length === 0)
      return;

    let apiRequestInput: ApiRequestInput = this.chatbotKnowledge.liveKnowledgeProperties.apiRequestInput;

    if (!!apiRequestInput.queryParams?.find( param => param.name === queryParamName)) {
      this.snackbarService.openSnackBar('Query param name already exists', 'error');
      return;
    }

    // @ts-ignore
    apiRequestInput.queryParams.push({name: queryParamName});
  }

  removeHttpQueryParam(param: string | undefined) {
    const apiRequestInput: ApiRequestInput = this.chatbotKnowledge.liveKnowledgeProperties.apiRequestInput;
    if (!apiRequestInput || !apiRequestInput.queryParams || !param)
      return;
    this.removeParamFromArray(apiRequestInput.queryParams, param);
  }

  isArrayEmptyEmpty(paramEntries: ParamEntry[] | undefined): boolean {
    if (!paramEntries)
      return true;
    if (paramEntries === undefined)
      return true;
    if (paramEntries.length === 0)
      return true;
    return false;
  }


  ngOnInit(): void {
    this.renderMaxAge();
  }

  validateKnowledgeName() {
    if (this.chatbotKnowledge.name === undefined || this.chatbotKnowledge.name.length === 0) {
      this.isValidKnowledgeName = true;
      this.okButtonEnabled = false;
    } else {
      this.isValidKnowledgeName = /^[a-zA-Z_$][a-zA-Z_$0-9]*$/.test(this.chatbotKnowledge.name);
      this.okButtonEnabled = this.isValidKnowledgeName;
    }
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  onOkClick(): void {
    this.dialogRef.close(this.chatbotKnowledge);
  }


  knowledgeTypeStaticLiveDataToggle() {
    if (this.chatbotKnowledge.knowledgeType === 'STATIC')
      this.chatbotKnowledge.knowledgeType = 'LIVEDATA';
    else
      this.chatbotKnowledge.knowledgeType = 'STATIC';

  }

  setContentTypeSearch(contentTypeSearch: 'SEMANTIC' | 'TEXT' | 'HYBRID'  ) {
    this.chatbotKnowledge.contentSearchType = contentTypeSearch;
  }
}

