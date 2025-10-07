import {ApiRequestInput} from "./api-request-input.model";

export interface LiveKnowledgeProperties {
    apiRequestInput: ApiRequestInput;
    maxAgeMinutes: number;
    sessionSpecific: boolean;
}