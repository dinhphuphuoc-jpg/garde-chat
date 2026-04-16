import {Component, Inject} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material/dialog';
import {SharedMaterialModule} from '../../shared-material.module';
import {FormsModule} from '@angular/forms';
import {LlmModelConfig, LlmProvider} from '../../models/llm-model-config.model';

@Component({
  selector: 'app-edit-llm-model-config',
  imports: [SharedMaterialModule, FormsModule],
  templateUrl: './edit-llm-model-config.html',
  styleUrl: './edit-llm-model-config.scss'
})
export class EditLlmModelConfig {
  llmModelConfig: LlmModelConfig;
  providers: LlmProvider[] = ['OPENAI', 'OLLAMA'];
  isValidConfigName: boolean = true;
  isNameProvided: boolean = false;
  showApiKey: boolean = false;

  constructor(public dialogRef: MatDialogRef<EditLlmModelConfig>,
              @Inject(MAT_DIALOG_DATA) public data: { llmModelConfig: LlmModelConfig }) {
    this.llmModelConfig = data.llmModelConfig;
  }

  ngOnInit(): void {
    this.validateConfigName();
  }

  validateConfigName() {
    if (!this.llmModelConfig.configName || this.llmModelConfig.configName.length === 0) {
      this.isValidConfigName = true;
      this.isNameProvided = false;
      return;
    }

    this.isValidConfigName = /^[a-zA-Z_$][a-zA-Z_$0-9]*$/.test(this.llmModelConfig.configName);
    this.isNameProvided = true;
  }

  canClickOk(): boolean {
    if (!this.isNameProvided || !this.isValidConfigName) {
      return false;
    }

    if (!this.llmModelConfig.provider) {
      return false;
    }

    if (!this.llmModelConfig.modelName || this.llmModelConfig.modelName.trim().length === 0) {
      return false;
    }

    return true;
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  toggleApiKeyVisibility(): void {
    this.showApiKey = !this.showApiKey;
  }
}
