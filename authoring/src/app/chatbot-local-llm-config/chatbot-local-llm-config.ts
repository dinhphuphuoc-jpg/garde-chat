import {Component, ViewChild} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {SharedMaterialModule} from '../shared-material.module';
import {LlmModelConfig} from '../models/llm-model-config.model';
import {EditLlmModelConfig} from '../dialog/edit-llm-model-config/edit-llm-model-config';
import {ActivatedRoute, Router} from '@angular/router';
import {ChatbotService} from '../service/chatbot-service';
import {MatTable} from '@angular/material/table';
import {SnackbarService} from '../service/snackbar-service';
import { v4 as uuidv4 } from 'uuid';

@Component({
  selector: 'app-chatbot-media-library',
  imports: [FormsModule, SharedMaterialModule],
  templateUrl: './chatbot-local-llm-config.html',
  styleUrl: './chatbot-local-llm-config.scss'
})

export class ChatbotLocalLlmConfig {
  llmModelConfigsMap: Map<string, LlmModelConfig> = new Map<string, LlmModelConfig>();
  editingLlmModelConfig: LlmModelConfig | undefined;
  providers: string[] = [ 'OPENAI', 'OLLAMA'];
  displayedColumns: string[] = ['configName', 'provider', 'modelName', 'baseUrl', 'apiKey',  'hipaaCompliant', 'actions'];
  loading: boolean = false;
  @ViewChild(MatTable) table: MatTable<any> | undefined;

  chatbotId: string = '';

  constructor(private route: ActivatedRoute,
              private router: Router,
              private snackbarService: SnackbarService,
              private chatbotService: ChatbotService) {
  }

  ngOnInit(): void {
    // this.environmentApiUrl = environment.apiUrl;
    this.route.paramMap.subscribe((params:any) => {
      let id = params.get('chatbotId');
      this.chatbotId = id;
      this.loadLlmModelConfigs();
    })
  }

  navigateBack() {
    this.router.navigateByUrl("/authorcanvas/" + this.chatbotId);
  }

  copyApiKey(apiKey: string) {
    navigator.clipboard.writeText(apiKey);
    this.snackbarService.openSnackBar('API key copied to clipboard', 'success');

  }


  loadLlmModelConfigs(): void {
    this.loading = true;
    this.chatbotService.getLocalLLMConfigs(this.chatbotId).subscribe({
      next: (configs: LlmModelConfig[]) => {
        this.llmModelConfigsMap.clear();
        configs?.forEach(config => {
          if (config.id !== undefined)
            this.llmModelConfigsMap.set(config.id, config);
        });
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      },
      complete: () => {
      }
    });
  }

  newConfigClick(): void {
    const newConfig: LlmModelConfig = {
      id: uuidv4(),
      configName: '',
      provider: 'OPENAI',
      modelName: '',
      apiKey: '',
      baseUrl: '',
      hipaaCompliant: false,
    };

    this.editingLlmModelConfig = newConfig;
  }

  getTableDatasource(): LlmModelConfig[] {
    return Array.from(this.llmModelConfigsMap.values());
  }

  okConfigClick(): void {
    if (!this.editingLlmModelConfig || !this.editingLlmModelConfig.id) {
      return;
    }

    //verify if the name is unique
    for (const [key, value] of this.llmModelConfigsMap) {
      if (key !== this.editingLlmModelConfig.id && value.configName === this.editingLlmModelConfig.configName) {
        alert('Config name must be unique');
        return;
      }
    }

    this.llmModelConfigsMap.set(this.editingLlmModelConfig.id, this.editingLlmModelConfig);
    this.persistLlmConfigs();
  }

  cancelConfigClick(): void {
    this.editingLlmModelConfig = undefined;
  }


  deleteConfigClick(llmModelConfig: LlmModelConfig): void {
    if (!llmModelConfig.id) {
      return;
    }

    if (!confirm(`Are you sure you want to delete config ${llmModelConfig.configName}?`)) {
      return;
    }

    this.llmModelConfigsMap.delete(llmModelConfig.id);
    this.persistLlmConfigs();
  }

  persistLlmConfigs() {
    this.loading = true;
    this.chatbotService.updateLocalLLMConfigs(this.chatbotId, Array.from(this.llmModelConfigsMap.values())).subscribe(value => {
        this.table?.renderRows();
        this.editingLlmModelConfig = undefined;
        this.loading = false;
      }
    )
  }

  editConfigClick(llmModelConfig: LlmModelConfig): void {
    this.editingLlmModelConfig = llmModelConfig;
  }
}
