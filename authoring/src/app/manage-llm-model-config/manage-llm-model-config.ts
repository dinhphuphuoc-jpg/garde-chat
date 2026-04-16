import {Component} from '@angular/core';
import {MatDialog} from '@angular/material/dialog';
import {FormsModule} from '@angular/forms';
import {SharedMaterialModule} from '../shared-material.module';
import {environment} from '../../environments/environment';
import {LlmModelConfig} from '../models/llm-model-config.model';
import {EditLlmModelConfig} from '../dialog/edit-llm-model-config/edit-llm-model-config';
import {LlmModelConfigService} from '../service/llm-model-config-service';

@Component({
  selector: 'app-manage-llm-model-config',
  imports: [
    SharedMaterialModule,
    FormsModule
  ],
  templateUrl: './manage-llm-model-config.html',
  styleUrl: './manage-llm-models.scss'
})
export class ManageLLMModelConfig {
  llmModelConfigs: LlmModelConfig[] = [];
  displayedColumns: string[] = ['configName', 'provider', 'modelName', 'baseUrl', 'hipaaCompliant', 'actions'];
  loading: boolean = false;
  userAuthorized = false;

  constructor(private llmModelConfigService: LlmModelConfigService,
              private dialog: MatDialog) {
  }

  ngOnInit(): void {
    this.loadLlmModelConfigs();
  }

  loadLlmModelConfigs(): void {
    this.loading = true;

    this.llmModelConfigService.getAll().subscribe({
      next: (configs: LlmModelConfig[]) => {
        this.llmModelConfigs = configs ?? [];
        this.userAuthorized = true;
        this.loading = false;
      },
      error: () => {
        this.userAuthorized = false;
        this.loading = false;
      },
      complete: () => {
      }
    });
  }

  newConfigClick(): void {
    const newConfig: LlmModelConfig = {
      id: '',
      configName: '',
      provider: 'OPENAI',
      modelName: '',
      apiKey: '',
      baseUrl: '',
      hipaaCompliant: false,
    };

    this.openEditDialog(newConfig);
  }

  editConfigClick(llmModelConfig: LlmModelConfig): void {
    if (!llmModelConfig || !llmModelConfig.id) {
      return;
    }

    this.llmModelConfigService.getById(llmModelConfig.id).subscribe({
      next: (config) => {
        this.openEditDialog(config);
      },
      error: (e: any) => {
        alert(e?.error || 'Error fetching LLM model config. You may not have rights to edit this config.');
      },
      complete: () => {
      }
    });

  }

  deleteConfigClick(llmModelConfig: LlmModelConfig): void {
    if (!llmModelConfig.id) {
      return;
    }

    if (!confirm(`Are you sure you want to delete config ${llmModelConfig.configName}?`)) {
      return;
    }

    this.llmModelConfigService.delete(llmModelConfig.id).subscribe({
      next: () => {
        this.loadLlmModelConfigs();
      },
      error: (e: any) => {
        alert(e?.error || 'Error deleting LLM model config');
      },
      complete: () => {
      }
    });
  }

  private openEditDialog(llmModelConfig: LlmModelConfig): void {
    const dialogRef = this.dialog.open(EditLlmModelConfig, {
      data: {llmModelConfig: JSON.parse(JSON.stringify(llmModelConfig))},
      disableClose: true,
      width: '700px',
    });

    dialogRef.afterClosed().subscribe((result: LlmModelConfig | undefined) => {
      if (!result) {
        return;
      }

      if (!result.id) {
        this.llmModelConfigService.create(result).subscribe({
          next: () => {
            this.loadLlmModelConfigs();
          },
          error: (e: any) => {
            alert(e?.error || 'Error creating LLM model config');
          },
          complete: () => {
          }
        });
        return;
      }

      this.llmModelConfigService.update(result).subscribe({
        next: () => {
          this.loadLlmModelConfigs();
        },
        error: (e: any) => {
          alert(e?.error || 'Error updating LLM model config');
        },
        complete: () => {
        }
      });
    });
  }
}
