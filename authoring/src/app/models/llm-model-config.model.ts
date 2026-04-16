export type LlmProvider = 'OPENAI' | 'OLLAMA';

export interface LlmModelConfig {
  id: string;
  configName: string;
  provider: LlmProvider;
  modelName: string;
  apiKey: string;
  baseUrl: string;
  hipaaCompliant: boolean;
  local?: boolean;
}
