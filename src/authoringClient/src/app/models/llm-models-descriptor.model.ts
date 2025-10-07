import {LlmModelDescriptor} from "./llm-model-descriptor.model";

export interface LlmModelsDescriptor {
    ollamaServerUrl: string;
    models: LlmModelDescriptor[];
    modelsAvailableToInstall: string[];
}

