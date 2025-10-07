import { Component } from '@angular/core';
import {LlmModelsDescriptor} from '../models/llm-models-descriptor.model';
import {LlmModelsService} from '../service/llm-models-service';
import {SharedMaterialModule} from '../shared-material.module';
import {FormsModule} from '@angular/forms';

@Component({
  selector: 'app-manage-llm-models',
    imports: [
      SharedMaterialModule,
      FormsModule
    ],
  templateUrl: './manage-llm-models.html',
  styleUrl: './manage-llm-models.scss'
})
export class ManageLlmModels {
  public llmModels: LlmModelsDescriptor | undefined;
  displayedColumns: string[] = ['name', 'model','modifiedAt', 'size', 'actions'];
  loading: boolean = false;
  userAuthorized = false;

  constructor(private llmModelsService: LlmModelsService) { }

  ngOnInit(): void {
    this.loadLlmModels();
  }

  loadLlmModels() {
    this.loading = true;

    this.llmModelsService.getAll().subscribe(
      {
        next: (v: any) => {
          this.llmModels = v;
          this.loading = false;
          this.userAuthorized = true;
        },
        error: (e: Error) => {
          this.loading = false;
          this.userAuthorized = false;
        },
        complete: () => {/*do nothing*/}
      }
    );
  }

  showAddButton(): boolean {
    if ( !this.userAuthorized || !this.llmModels )
      return false;

    return this.llmModels.modelsAvailableToInstall && this.llmModels.modelsAvailableToInstall.length > 0;
  }

  installModel(modelName:string) {
    this.llmModelsService.installModel(modelName).subscribe(
      {
        next: (v: any) => {
          this.loadLlmModels();
        },
        error: (e: Error) => {
        },
        complete: () => {/*do nothing*/}
      }
    );

  }

  uninstallModel(modelName:string) {
    if (!confirm('Are you sure you want to uninstall the model '+modelName+'? All chatbots using this model will be affected.'))
      return;

    this.llmModelsService.uninstallModel(modelName).subscribe(
      {
        next: (v: any) => {
          this.loadLlmModels();
        },
        error: (err: any) => {
          let errorMessage: string = 'Error uninstalling model';

          if (err.headers && err.headers.get('Chatbot-Error-Message')) {
            errorMessage = err.headers.get('Chatbot-Error-Message');
          }


          alert('Error uninstalling model '+ modelName +'.' + errorMessage );

        },
        complete: () => {/*do nothing*/}
      }
    );
  }

  formatBytes(bytes: number): string {
    if (bytes === 0) return "0B"; // Handle zero bytes case

    const sizes = ["B", "KB", "MB", "GB", "TB", "PB"]; // Define units
    const i = Math.floor(Math.log(bytes) / Math.log(1024)); // Determine the unit

    // Format the number to 2 decimal places and append the appropriate unit
    return (bytes / Math.pow(1024, i)).toFixed(2) + sizes[i];
  }


}
