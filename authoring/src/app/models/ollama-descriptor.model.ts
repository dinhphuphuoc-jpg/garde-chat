import {OllamaModelDescriptor} from "./llm-model-descriptor.model";

export interface OllamaDescriptor {
    ollamaServerUrl: string;
    models: OllamaModelDescriptor[];
    modelsAvailableToInstall: string[];
}

